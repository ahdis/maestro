/*
 * Copyright 2025-2026 IHE International.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.ihe.gazelle.maestro.engine.business;

import net.ihe.gazelle.errorhandling.business.UnexpectedErrorBuilder;
import net.ihe.gazelle.lang.TimeoutRuntimeException;
import net.ihe.gazelle.maestro.api.business.message.SkipTestStep;
import net.ihe.gazelle.maestro.api.business.message.StartStepRun;
import net.ihe.gazelle.maestro.api.business.message.StepRunFinished;
import net.ihe.gazelle.maestro.api.business.property.MissingPropertyException;
import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReportBuilder;
import net.ihe.gazelle.maestro.api.business.testreport.validator.StepRunReportValidator;
import net.ihe.gazelle.maestro.engine.business.context.SessionStore;
import net.ihe.gazelle.maestro.engine.business.context.TestRunSession;
import net.ihe.gazelle.maestro.spi.business.StepExecutor;
import net.ihe.gazelle.maestro.spi.business.StepRun;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CancellationException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * A stepRunnerJob receive a message from producer to execute Step, launch execution and send a result to Maestro Listener
 */
public class StepRunner {

    private static final Logger LOG = LoggerFactory.getLogger(StepRunner.class);

    private final StepExecutorProvider stepExecutorProvider;
    private final StepRunEventProducer stepRunEventProducer;
    private final SessionStore<TestRunSession> testSessionStore;
    private final StepRunReportValidator stepRunReportValidator = new StepRunReportValidator();

    /**
     * Creates a new {@code StepRunner} with the specified executor provider and event producer.
     *
     * @param stepExecutorProvider the provider used to obtain {@link StepExecutor} instances for executing steps
     * @param stepRunEventProducer the producer used to notify step run events
     * @param testSessionStore     the store used to obtain {@link TestRunSession} instances for the current session
     */
    public StepRunner(StepExecutorProvider stepExecutorProvider, StepRunEventProducer stepRunEventProducer, SessionStore<TestRunSession> testSessionStore) {
        this.stepExecutorProvider = stepExecutorProvider;
        this.stepRunEventProducer = stepRunEventProducer;
        this.testSessionStore = testSessionStore;
    }

    /**
     * Execute Step with a stepRunner corresponding to the step
     *
     * @param startStepRun Message containing a step to run
     */
    public void run(StartStepRun startStepRun) {
        long started = System.nanoTime();
        StepRun stepRun = startStepRun.getStepRun();
        try {
            StepExecutor executor = stepExecutorProvider.getExecutor(startStepRun.getSessionId(), stepRun);
            Instant expirationTimestamp = startStepRun.getExpirationTimestamp();
            if (expirationTimestamp != null) {
                long timeoutMillis = Duration.between(Instant.now(), expirationTimestamp).toMillis();
                if (timeoutMillis <= 0) {
                    String message = "Session expired before executing step " + stepRun.getName();
                    throw new TimeoutRuntimeException(message, new TimeoutException(message));
                }
                stepRun.setTimeout(timeoutMillis);
            }
            StepRunReport report = executor.execute(stepRun);
            stepRunReportValidator.validate(report).orThrow(IllegalStateException::new);
            stepRunEventProducer.notify(
                    new StepRunFinished(
                            startStepRun.getSessionId(),
                            startStepRun.getTestId(),
                            stepRun.getName(),
                            stepRun,
                            report
                    )
            );
        } catch (CancellationException _) {
            LOG.atDebug().log("Step {} execution cancelled", startStepRun.getStepRun().getName());
        } catch (UnknownStepException | MissingPropertyException | ClassCastException e) {
            // User error, due to bad test definition
            LOG.atDebug().setCause(e).log("Unable to run step");
            stepRunEventProducer.notify(
                    new StepRunFinished(
                            startStepRun.getSessionId(),
                            startStepRun.getTestId(),
                            stepRun.getName(),
                            stepRun,
                            buildErrorReport(stepRun, e)
                    )
            );
        } catch (Exception e) {
            // Unexpected error
            LOG.error("Unexpected error while running step: sessionId={}, testId={}, stepIndex={}, elapsedMs={}",
                    startStepRun.getSessionId(), startStepRun.getTestId(), startStepRun.getStepIndex(),
                    TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started), e);
            stepRunEventProducer.notify(
                    new StepRunFinished(startStepRun.getSessionId(), startStepRun.getTestId(), stepRun.getName(),
                            stepRun, buildErrorReport(stepRun, e))
            );
        }
    }

    /**
     * Handles asynchronously a {@link SkipTestStep} event by delegating execution to {@link StepRunner}.
     *
     * @param skipTestStep the skip test step event
     */
    public void skip(SkipTestStep skipTestStep) {
        TestRunSession session = testSessionStore.getSession(skipTestStep.getSessionId());
        StepRunReport report = new StepRunReportBuilder()
                .setStepName(skipTestStep.getStepName())
                .setType(session.currentStep().getType())
                .setResult(StepResult.SKIPPED)
                .build();
        stepRunEventProducer.notify(new StepRunFinished(
                skipTestStep.getSessionId(),
                skipTestStep.getTestId(),
                skipTestStep.getStepName(),
                new StepRun(session.currentStep(), session.getContext()),
                report
        ));
    }

    private static StepRunReport buildErrorReport(StepRun stepRun, Throwable e) {
        return new StepRunReportBuilder()
                .setStepName(stepRun.getName())
                .setType(stepRun.getType())
                .setResult(StepResult.INCONCLUSIVE)
                .addUnexpectedError(new UnexpectedErrorBuilder().fromThrowable(e))
                .build();
    }

}
