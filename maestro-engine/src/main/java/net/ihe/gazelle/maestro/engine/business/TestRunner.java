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
import net.ihe.gazelle.maestro.api.business.InvalidTestRunException;
import net.ihe.gazelle.maestro.api.business.message.*;
import net.ihe.gazelle.maestro.api.business.message.Error;
import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.test.Test;
import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.api.business.testreport.TestBuilder;
import net.ihe.gazelle.maestro.api.business.testreport.TestRunReportBuilder;
import net.ihe.gazelle.maestro.api.business.testrun.TestRun;
import net.ihe.gazelle.maestro.api.business.testrun.TestRunValidator;
import net.ihe.gazelle.maestro.engine.business.context.SessionStore;
import net.ihe.gazelle.maestro.engine.business.context.TestRunSession;
import net.ihe.gazelle.maestro.spi.business.StepRun;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serial;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;

/**
 * TestRunner is responsible for executing {@link TestRun} instances step by step,
 * managing session state, and notifying observers of execution progress and results.
 */
public class TestRunner {

    private static final Logger LOG = LoggerFactory.getLogger(TestRunner.class);

    private final SessionStore<TestRunSession> sessionStore;
    private final TestRunEventProducer testRunEventProducer;
    private final TestRunValidator testRunValidator = new TestRunValidator();

    /**
     * Creates a new {@code TestRunner} with the specified session store and event producer.
     *
     * @param sessionStore         the store used to manage {@link TestRunSession} instances
     * @param testRunEventProducer the producer used to send test run events
     */
    public TestRunner(SessionStore<TestRunSession> sessionStore, TestRunEventProducer testRunEventProducer) {
        this.sessionStore = sessionStore;
        this.testRunEventProducer = testRunEventProducer;
    }

    /**
     * Executes a {@link TestRun} as specified by a {@link StartTestRun} event.
     * Manages session state and handles exceptions during execution.
     *
     * @param startTestRun the event containing the test run to execute and session information
     */
    public void run(StartTestRun startTestRun) {
        String sessionId = startTestRun.getSessionId();
        TestRun testRun = startTestRun.getTestRun();
        try {
            testRunValidator.validate(testRun).orThrow(InvalidTestRunException::new);
            TestRunSession testRunSession = getOrCreateTestRunSession(startTestRun);
            runNextStep(testRunSession, sessionId, testRun.getTest().getId());
        } catch (Exception e) {
            Test test = testRun.getTest();
            LOG.atError().setCause(e).log("Error running test {}", test.getName());
            sessionStore.removeSession(sessionId);
            testRunEventProducer.notify(
                    new TestRunFinished(sessionId, testRun,
                            newTestRunReportBuilder(test)
                                    .addUnexpectedError(new UnexpectedErrorBuilder().fromThrowable(e))
                                    .build()
                    ).setTestSessionId(startTestRun.getTestSessionId())
            );
        }
    }

    /**
     * Restores execution for an existing test run session by retrieving the session state and
     * producing a {@link StartStepRun} command for the session's current step.
     *
     * @param restoreTestRun the restore command containing the session identifier of the test run to restore
     */
    public void restore(RestoreTestRun restoreTestRun) {
        TestRunSession session = sessionStore.getSession(restoreTestRun.getSessionId());
        if (session != null) {
            Runnable action = () -> testRunEventProducer.command(
                    new StartStepRun(
                            restoreTestRun.getSessionId(),
                            session.getTestRun().getTest().getId(),
                            session.currentStepIndex(),
                            new StepRun(session.currentStep(), session.getContext())
                    ).setExpirationTimestamp(session.getExpirationTimestamp())
            );
            if (!Objects.equals(
                    session.currentStep().getName(),
                    restoreTestRun.getLastFinishedStepName()
            )) {
                RestoredStepRunFinished restoredStepRunFinished = buildRestoredStepRunFinished(
                        restoreTestRun,
                        session
                );
                testRunEventProducer.notify(restoredStepRunFinished, action);
            } else {
                action.run();
            }
        } else {
            LOG.atError().log("Tried to restore a test run but could not find the persisted session linked to that run {}", restoreTestRun.getSessionId());
            testRunEventProducer.notify(new Error()
                    .setSessionId(restoreTestRun.getSessionId())
                    .setErrorMessage("Tried to restore a test run but could not find the persisted session linked to that run " + restoreTestRun.getSessionId()));
        }
    }

    private RestoredStepRunFinished buildRestoredStepRunFinished(RestoreTestRun restoreTestRun, TestRunSession session) {
        List<StepRunReport> stepReports = session.getStepReports();
        int lastPushedReportIndex = IntStream.range(0, stepReports.size())
                .filter(index -> Objects.equals(restoreTestRun.getLastFinishedStepName(), stepReports.get(index).getStepName()))
                .findFirst()
                .orElse(-1);

        RestoredStepRunFinished restored = new RestoredStepRunFinished()
                .setSessionId(restoreTestRun.getSessionId());

        // The named report was already pushed. If it is absent, resend all reports so restore can recover.
        stepReports.stream()
                .skip(lastPushedReportIndex + 1L)
                .map(report -> new StepRunFinished()
                        .setSessionId(restoreTestRun.getSessionId())
                        .setTestId(session.getTestRun().getTest().getId())
                        .setStepName(report.getStepName())
                        .setStepRunReport(report))
                .forEach(restored::addStepRunFinished);

        return restored;
    }

    /**
     * Aborts the execution by canceling all futures and closing the session.
     *
     * @param abortExecution the abort execution event
     */
    public void abort(AbortExecution abortExecution) {
        TestRunSession session = sessionStore.getSession(abortExecution.getSessionId());
        session.closeEvidence();
        sessionStore.removeSession(abortExecution.getSessionId());
    }

    /**
     * Handles a {@link StepRunFinished} event by updating the session state,
     * executing the next step if available, or finishing the test run.
     *
     * @param stepRunFinished the finished step run event to process
     */
    public void listen(StepRunFinished stepRunFinished) {
        String sessionId = stepRunFinished.getSessionId();
        TestRunSession testRunSession = sessionStore.getSession(sessionId);
        if (testRunSession != null) {
            try {
                if (testRunSession.currentStep().getName().equals(stepRunFinished.getStepName())) {
                    updateSessionState(stepRunFinished, testRunSession);
                    if (isPreviousStepSuccessful(stepRunFinished) && testRunSession.hasNextStep()) {
                        runNextStep(testRunSession, sessionId, stepRunFinished.getTestId());
                    } else {
                        finishTest(sessionId, testRunSession);
                    }
                } else {
                    LOG.atDebug().log("Received step run finished for step {} but current step is {}", stepRunFinished.getStepName(), testRunSession.currentStep().getName());
                }
            } catch (Exception e) {
                TestRun testRun = testRunSession.getTestRun();
                LOG.atError().setCause(e).log("Error running test {}", testRun.getTest().getName());
                testRunSession.closeEvidence();
                sessionStore.removeSession(sessionId);
                addEvidencesToReport(testRunSession);
                testRunEventProducer.notify(
                        new TestRunFinished(sessionId, testRun,
                                newTestRunReportBuilder(testRun.getTest())
                                        .addStepRunReports(testRunSession.getStepReports())
                                        .setInputs(testRun.getInputs())
                                        .addUnexpectedError(new UnexpectedErrorBuilder().fromThrowable(e))
                                        .build()
                        ).setTestSessionId(testRunSession.getTestSessionId())
                );
            }
        }
    }

    private TestRunSession getOrCreateTestRunSession(StartTestRun startTestRun) {
        if (sessionStore.hasSession(startTestRun.getSessionId())) {
            return sessionStore.getSession(startTestRun.getSessionId());
        }
        TestRunSession testRunSession = new TestRunSession(startTestRun.getTestRun())
                .setTestSessionId(startTestRun.getTestSessionId())
                .setExpirationTimestamp(startTestRun.getExpirationTimestamp());
        sessionStore.putSession(startTestRun.getSessionId(), testRunSession, startTestRun.getExpirationTimestamp());
        return testRunSession;
    }

    private void finishTest(String sessionId, TestRunSession testRunSession) {
        testRunSession.closeEvidence();
        sessionStore.removeSession(sessionId);
        addEvidencesToReport(testRunSession);

        // VLD: keep only resolvable inputs in the report (fix problem of deserialization of references)
        List<Property> inputs = testRunSession.getTestRun().getInputs().stream()
                .filter(property -> !property.isReference())
                .toList();

        testRunEventProducer.notify(
                new TestRunFinished(sessionId, testRunSession.getTestRun(),
                        newTestRunReportBuilder(testRunSession.getTestRun().getTest())
                                .addStepRunReports(testRunSession.getStepReports())
                                .setInputs(inputs)
                                .build()
                ).setTestSessionId(testRunSession.getTestSessionId())
        );
    }

    private void runNextStep(TestRunSession testRunSession, String sessionId, String testId) {
        Step nextStep = testRunSession.nextStep();
        sessionStore.putSession(sessionId, testRunSession, testRunSession.getExpirationTimestamp());
        testRunEventProducer.command(new StartStepRun(
                sessionId,
                testId,
                testRunSession.currentStepIndex(),
                new StepRun(nextStep, testRunSession.getContext())
        ).setExpirationTimestamp(testRunSession.getExpirationTimestamp()));
    }

    private void updateSessionState(StepRunFinished stepRunFinished, TestRunSession testRunSession) {
        StepRunReport stepRunReport = stepRunFinished.getStepRunReport();
        testRunSession.addStepRunReport(stepRunReport);
        testRunSession.addPropertiesToContext(
                mapOutputs(testRunSession.currentStep(), stepRunReport)
        );
    }

    private void addEvidencesToReport(TestRunSession testRunSession) {
        for (PutEvidence putEvidence : testRunSession.getEvidences()) {
            for (StepRunReport stepRunReport : testRunSession.getStepReports()) {
                if (putEvidence.getStepName().equals(stepRunReport.getStepName())) {
                    List<Property> evidence = stepRunReport.getEvidences();
                    evidence.removeIf(existing ->
                            existing.getName().equals(putEvidence.getContent().getName()));
                    evidence.add(putEvidence.getContent());
                    stepRunReport.setEvidences(evidence);
                }
            }
        }
    }

    private boolean isPreviousStepSuccessful(StepRunFinished stepRunFinished) {
        return StepResult.PASSED.equals(stepRunFinished.getStepRunReport().getResult())
                || StepResult.DONE.equals(stepRunFinished.getStepRunReport().getResult())
                || StepResult.SKIPPED.equals(stepRunFinished.getStepRunReport().getResult());
    }

    private static List<Property> mapOutputs(Step step, StepRunReport stepRunReport) {
        return step.getOutputMappings().entrySet().stream()
                .map(entry -> mapOutput(entry, stepRunReport.getOutputs()))
                .toList();
    }

    private static Property mapOutput(Map.Entry<String, String> outputMapping, List<Property> outputs) {
        return outputs.stream()
                .filter(output -> output.getName().equals(outputMapping.getKey()))
                .findFirst()
                .orElseThrow(
                        () -> new InvalidOutputMappingException("There is no output named " + outputMapping.getKey()))
                .copy()
                .setName(outputMapping.getValue());
    }

    private static TestRunReportBuilder newTestRunReportBuilder(Test test) {
        return new TestRunReportBuilder()
                .setTest(new TestBuilder()
                        .setId(test.getId())
                        .setName(test.getName())
                        .setGradingMethod(test.getGradingMethod()));
    }

    /**
     * Exception thrown when an output mapping of a {@link Step} or {@link StepRun} is invalid.
     */
    public static class InvalidOutputMappingException extends RuntimeException {

        @Serial
        private static final long serialVersionUID = 1727233135259169863L;

        /**
         * Creates a new {@code InvalidOutputMappingException} with the specified message.
         *
         * @param message the detail message describing the invalid output mapping
         */
        public InvalidOutputMappingException(String message) {
            super(message);
        }
    }
}
