/*
 * Copyright 2026 IHE International.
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

import net.ihe.gazelle.maestro.api.business.message.SkipTestStep;
import net.ihe.gazelle.maestro.api.business.message.StartStepRun;
import net.ihe.gazelle.maestro.api.business.message.StepRunFinished;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.test.Test;
import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.api.business.testrun.TestRun;
import net.ihe.gazelle.maestro.engine.business.context.SessionStore;
import net.ihe.gazelle.maestro.engine.business.context.TestRunSession;
import net.ihe.gazelle.maestro.engine.business.mock.ScriptedStepExecutorProvider;
import net.ihe.gazelle.maestro.engine.technical.dao.SessionStoreCache;
import net.ihe.gazelle.maestro.spi.business.StepRun;
import org.junit.jupiter.api.BeforeEach;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class StepRunnerTest {

    private ScriptedStepExecutorProvider executorProvider;
    private RecordingStepRunEventProducer eventProducer;
    private SessionStore<TestRunSession> testRunSessionStore;
    private StepRunner stepRunner;
    private Step step;

    @BeforeEach
    void setUp() {
        executorProvider = new ScriptedStepExecutorProvider();
        eventProducer = new RecordingStepRunEventProducer();
        testRunSessionStore = new SessionStoreCache<>();
        stepRunner = new StepRunner(executorProvider, eventProducer, testRunSessionStore);
        step = new Step().setName("Step 1").setType("SIMULATION");
    }

    @org.junit.jupiter.api.Test
    void runDelegatesToExecutorAndEmitsReport() {
        StepRunReport report = new StepRunReport()
                .setStepName("Step 1")
                .setType("SIMULATION")
                .setResult(StepResult.PASSED);

        executorProvider.withExecutor("Step 1", stepRun -> {
            assertThat(stepRun.getTimeout(), allOf(greaterThan(0L), lessThanOrEqualTo(60_000L)));
            return report;
        });

        stepRunner.run(new StartStepRun(
                "123456", "abc123", 4,
                new StepRun(step, step.getProperties()))
                .setExpirationTimestamp(Instant.now().plusSeconds(60))
        );

        StepRunFinished finished = eventProducer.awaitFinishedEvent(Duration.ofSeconds(2));
        assertEquals("Step 1", finished.getStepName());
        assertEquals("123456", finished.getSessionId());
        assertEquals("abc123", finished.getTestId());
        assertThat(finished.getStepRunReport(), sameInstance(report));
    }

    @org.junit.jupiter.api.Test
    void skipEmitsSkippedReportWithStepInformation() throws InterruptedException {
        StringProperty context = new StringProperty("patient", "123");
        TestRunSession session = new TestRunSession(
                new TestRun()
                        .setTest(new Test()
                                .setId("abc123")
                                .setSteps(List.of(step))
                        )
        ).setContext(List.of(context));
        session.nextStep();
        testRunSessionStore.putSession("skip-session", session, Instant.now().plusSeconds(60));

        CountDownLatch stepStarted = new CountDownLatch(1);
        CountDownLatch allowStepToFinish = new CountDownLatch(1);
        executorProvider.withExecutor("Step 1", stepRun -> {
            try {
                stepStarted.countDown();
                if (!allowStepToFinish.await(5, TimeUnit.SECONDS)) {
                    throw new TimeoutException("Timed out waiting for the test to release the step");
                }
                return new StepRunReport()
                        .setStepName("Step 1")
                        .setType("SIMULATION")
                        .setResult(StepResult.PASSED);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        CompletableFuture<StepRunReport> future = new CompletableFuture<>();
        future.defaultExecutor()
                .execute(() -> stepRunner.run(new StartStepRun(
                        "skip-session", "abc123", 4,
                        new StepRun(step, step.getProperties()))
                        .setExpirationTimestamp(Instant.now().plusSeconds(60))
                ));

        assertThat(stepStarted.await(5, TimeUnit.SECONDS), is(true));

        stepRunner.skip(new SkipTestStep()
                .setSessionId("skip-session")
                .setTestId("skip-test")
                .setStepName("Step 1"));

        StepRunFinished finished = eventProducer.awaitFinishedEvent(Duration.ofSeconds(2));
        future.complete(finished.getStepRunReport());
        assertEquals("skip-session", finished.getSessionId());
        assertEquals("skip-test", finished.getTestId());
        assertEquals("Step 1", finished.getStepName());
        assertEquals("Step 1", finished.getStepRunReport().getStepName());
        assertEquals("SIMULATION", finished.getStepRunReport().getType());
        assertEquals(StepResult.SKIPPED, finished.getStepRunReport().getResult());
        allowStepToFinish.countDown();
    }

    @org.junit.jupiter.api.Test
    void runHonorsTimeoutProperty() {
        step.setTimeout(50L);
        executorProvider.withExecutor("Step 1", stepRun -> {
            assertEquals(50L, stepRun.getTimeout());
            return new StepRunReport()
                    .setStepName("Step 1")
                    .setType("SIMULATION")
                    .setResult(StepResult.PASSED);
        });

        stepRunner.run(new StartStepRun(
                "session-timeout",
                "test",
                0,
                new StepRun(step, step.getProperties())
        ));

        StepRunFinished finished = eventProducer.awaitFinishedEvent(Duration.ofSeconds(2));
        assertEquals(StepResult.PASSED, finished.getStepRunReport().getResult());
    }

    @org.junit.jupiter.api.Test
    void runSkipsExecutionWhenSessionHasExpired() {
        executorProvider.withExecutor("Step 1", stepRun -> fail("Expired steps must not execute"));

        stepRunner.run(new StartStepRun("expired-session", "test", 0, new StepRun(step, step.getProperties()))
                .setExpirationTimestamp(Instant.now().minusSeconds(1)));

        StepRunFinished finished = eventProducer.awaitFinishedEvent(Duration.ofSeconds(2));
        assertEquals(StepResult.INCONCLUSIVE, finished.getStepRunReport().getResult());
        assertThat(finished.getStepRunReport().getUnexpectedErrors(), hasSize(1));
    }

    @org.junit.jupiter.api.Test
    void runHandlesUnknownStepException() {
        stepRunner.run(
                new StartStepRun(
                        "session-unknown",
                        "test",
                        0,
                        new StepRun(step, step.getProperties())
                )
        );

        StepRunFinished finished = eventProducer.awaitFinishedEvent(Duration.ofSeconds(2));
        assertThat(finished.getStepRunReport().getResult(), is(StepResult.INCONCLUSIVE));
        assertThat(finished.getStepRunReport().getUnexpectedErrors(), is(not(empty())));
    }

    @org.junit.jupiter.api.Test
    void runPropagatesExecutorExceptionsAsInconclusiveReports() {
        executorProvider.withExecutor("Step 1", stepRun -> {
            throw new RuntimeException("boom");
        });

        stepRunner.run(
                new StartStepRun(
                        "session-exception",
                        "test",
                        0,
                        new StepRun(step, step.getProperties())
                )
        );

        StepRunFinished finished = eventProducer.awaitFinishedEvent(Duration.ofSeconds(2));
        assertThat(finished.getStepRunReport().getResult(), is(StepResult.INCONCLUSIVE));
        assertEquals("Step 1", finished.getStepName());
        assertThat(finished.getStepRunReport().getUnexpectedErrors(), is(not(empty())));
    }

    private static final class RecordingStepRunEventProducer implements StepRunEventProducer {
        private final BlockingQueue<StepRunFinished> queue = new LinkedBlockingQueue<>();

        @Override
        public void notify(StepRunFinished stepRunFinished) {
            queue.add(stepRunFinished);
        }


        StepRunFinished awaitFinishedEvent(Duration timeout) {
            try {
                StepRunFinished event = queue.poll(timeout.toMillis(), TimeUnit.MILLISECONDS);
                if (event == null) {
                    throw new AssertionError("No StepRunFinished received within " + timeout);
                }
                return event;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AssertionError("Interrupted while waiting for StepRunFinished", e);
            }
        }
    }

}
