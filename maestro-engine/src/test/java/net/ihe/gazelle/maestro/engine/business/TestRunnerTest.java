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

import net.ihe.gazelle.maestro.api.business.message.*;
import net.ihe.gazelle.maestro.api.business.message.Error;
import net.ihe.gazelle.maestro.api.business.message.RestoreTestRun;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.GradingMethod;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.test.Test;
import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.api.business.testrun.TestRun;
import net.ihe.gazelle.maestro.engine.business.context.TestRunSession;
import net.ihe.gazelle.maestro.engine.technical.dao.SessionStoreCache;
import net.ihe.gazelle.maestro.spi.business.StepRun;
import net.ihe.gazelle.security.business.acl.AccessControlList;
import org.junit.jupiter.api.BeforeEach;

import java.util.ArrayList;
import java.util.List;
import java.time.Instant;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class TestRunnerTest {

    private SessionStoreCache<TestRunSession> sessionStore;
    private RecordingTestRunEventProducer eventProducer;
    private TestRunner testRunner;
    private Step firstStep;
    private TestRun testRun;

    @BeforeEach
    void setUp() {
        sessionStore = new SessionStoreCache<>();
        eventProducer = new RecordingTestRunEventProducer();
        testRunner = new TestRunner(sessionStore, eventProducer);

        firstStep = new Step().setName("First").setType("SIM").addOutputMapping("payload", "firstPayload");
        Step secondStep = new Step().setName("Second").setType("SIM");

        Test test = new Test()
                .setId("test-1")
                .setName("Test 1")
                .setGradingMethod(GradingMethod.AUTOMATED)
                .setSteps(List.of(firstStep, secondStep));

        testRun = new TestRun()
                .setTest(test)
                .setInputs(List.of(new StringProperty("input", "value")))
                .setAccessControlList(new AccessControlList().setPublic(true));
    }

    @org.junit.jupiter.api.Test
    void runStoresSessionAndStartsFirstStep() {
        testRunner.run(new StartTestRun("session-1", testRun));

        assertThat(sessionStore.hasSession("session-1"), is(true));
        assertThat(eventProducer.getCommands(), hasSize(1));

        StartStepRun command = eventProducer.getCommands().getFirst();
        assertThat(command.getStepRun().hasProperty("input"), is(true));
        assertThat(command.getTestId(), equalTo(testRun.getTest().getId()));
    }

    @org.junit.jupiter.api.Test
    void listenAddsOutputsAndTriggersNextStep() {
        testRunner.run(new StartTestRun("session-ctx", testRun));
        StartStepRun firstCommand = eventProducer.getCommands().getFirst();

        StepRunReport report = new StepRunReport()
                .setStepName("First")
                .setType("SIM")
                .setResult(StepResult.PASSED)
                .setOutputs(List.of(new StringProperty("payload", "abc")));

        testRunner.listen(
                new StepRunFinished("session-ctx", testRun.getTest().getId(), "First", firstCommand.getStepRun(), report)
        );

        assertThat(sessionStore.getSession("session-ctx").getContext(), hasItem(
                allOf(hasProperty("name", equalTo("firstPayload")), hasProperty("value", equalTo("abc")))
        ));
        assertThat(eventProducer.getCommands(), hasSize(2));
        StartStepRun secondCommand = eventProducer.getCommands().get(1);
        assertThat(secondCommand.getStepRun().hasProperty("firstPayload"), is(true));
    }

    @org.junit.jupiter.api.Test
    void listenOnLastStepBuildsTestRunReportAndClearsSession() {
        testRunner.run(new StartTestRun("session-last", testRun));
        StartStepRun firstCommand = eventProducer.getCommands().getFirst();

        StepRunReport firstReport = new StepRunReport()
                .setStepName("First")
                .setType("SIM")
                .setResult(StepResult.PASSED)
                .setOutputs(List.of(new StringProperty("payload", "abc")));

        testRunner.listen(
                new StepRunFinished("session-last", testRun.getTest().getId(), "First", firstCommand.getStepRun(), firstReport)
        );

        StartStepRun secondCommand = eventProducer.getCommands().get(1);
        StepRunReport secondReport = new StepRunReport()
                .setStepName("Second")
                .setType("SIM")
                .setResult(StepResult.PASSED);

        testRunner.listen(
                new StepRunFinished("session-last", testRun.getTest().getId(), "Second", secondCommand.getStepRun(), secondReport)
        );

        assertThat(sessionStore.hasSession("session-last"), is(false));
        assertThat(eventProducer.getNotifications(), hasSize(1));
        TestRunFinished notification = eventProducer.getNotifications().getFirst();
        assertThat(notification.getTestRunReport().getStepRunReports(), hasSize(2));
    }

    @org.junit.jupiter.api.Test
    void restoreResumesCurrentStepFromStoredSession() {
        Instant expiration = Instant.now().plusSeconds(120);
        StartTestRun start = new StartTestRun("session-restore", testRun)
                .setExpirationTimestamp(expiration);
        testRunner.run(start);
        StartStepRun firstCommand = eventProducer.getCommands().getFirst();

        StepRunReport firstReport = new StepRunReport()
                .setStepName("First")
                .setType("SIM")
                .setResult(StepResult.PASSED)
                .setOutputs(List.of(new StringProperty("payload", "restored-value")));

        testRunner.listen(new StepRunFinished(
                "session-restore",
                testRun.getTest().getId(),
                "First",
                firstCommand.getStepRun(),
                firstReport
        ));

        TestRunner restartedRunner = new TestRunner(sessionStore, eventProducer);
        int commandCountBeforeRestore = eventProducer.getCommands().size();
        restartedRunner.restore(new RestoreTestRun()
                .setSessionId("session-restore")
                .setLastFinishedStepName("First"));

        assertThat(eventProducer.getCommands(), hasSize(commandCountBeforeRestore + 1));
        StartStepRun resumedCommand = eventProducer.getCommands().getLast();
        assertThat(resumedCommand.getStepIndex(), equalTo(1));
        assertThat(resumedCommand.getStepRun().getName(), equalTo("Second"));
        assertThat(resumedCommand.getStepRun().hasProperty("firstPayload"), is(true));
        assertThat(resumedCommand.getExpirationTimestamp(), equalTo(expiration));
        assertThat(eventProducer.getNotifications(), empty());
    }

    @org.junit.jupiter.api.Test
    void restorePublishesStoredStepReportsAfterLastFinishedStepBeforeResumingCurrentStep() {
        Step secondStep = new Step().setName("Second").setType("SIM");
        Step thirdStep = new Step().setName("Third").setType("SIM");
        Test threeStepTest = new Test()
                .setId("test-restore-reports")
                .setName("Test restore reports")
                .setGradingMethod(GradingMethod.AUTOMATED)
                .setSteps(List.of(firstStep, secondStep, thirdStep));
        TestRun threeStepRun = new TestRun()
                .setTest(threeStepTest)
                .setInputs(List.of(new StringProperty("input", "value")))
                .setAccessControlList(new AccessControlList().setPublic(true));

        testRunner.run(
                new StartTestRun("session-restore-reports", threeStepRun)
                        .setExpirationTimestamp(50L)
        );
        StartStepRun firstCommand = eventProducer.getCommands().getFirst();
        StepRunReport firstReport = new StepRunReport()
                .setStepName("First")
                .setType("SIM")
                .setResult(StepResult.PASSED)
                .addOutput(new StringProperty()
                        .setName("payload")
                        .setValue("test"));
        testRunner.listen(new StepRunFinished(
                "session-restore-reports",
                threeStepTest.getId(),
                "First",
                firstCommand.getStepRun(),
                firstReport)
        );

        StartStepRun secondCommand = eventProducer.getCommands().getLast();
        StepRunReport secondReport = new StepRunReport()
                .setStepName("Second")
                .setType("SIM")
                .setResult(StepResult.PASSED);
        testRunner.listen(new StepRunFinished(
                "session-restore-reports",
                threeStepTest.getId(),
                "Second",
                secondCommand.getStepRun(),
                secondReport)
        );

        sessionStore.getSession("session-restore-reports")
                .setStepReports(List.of(firstReport, secondReport));
        int commandCountBeforeRestore = eventProducer.getCommands().size();
        testRunner.restore(new RestoreTestRun()
                .setSessionId("session-restore-reports")
                .setLastFinishedStepName("First"));

        assertThat(eventProducer.getRestored(), hasSize(1));
        RestoredStepRunFinished restored = eventProducer.getRestored().getFirst();
        assertThat(restored.getStepRunsFinished(), hasSize(1));
        StepRunFinished restoredSecondStep = restored.getStepRunsFinished().getFirst();
        assertThat(restoredSecondStep.getSessionId(), equalTo("session-restore-reports"));
        assertThat(restoredSecondStep.getTestId(), equalTo(threeStepTest.getId()));
        assertThat(restoredSecondStep.getStepName(), equalTo("Second"));
        assertThat(restoredSecondStep.getStepRunReport(), sameInstance(secondReport));
        assertThat(eventProducer.getCommands(), hasSize(commandCountBeforeRestore + 1));
        assertThat(eventProducer.getCommands().getLast().getStepRun().getName(), equalTo("Third"));
    }

    @org.junit.jupiter.api.Test
    void restoreOfUnknownSessionSendsError() {
        testRunner.restore(new RestoreTestRun().setSessionId("unknown-session"));

        assertThat(eventProducer.getCommands(), empty());
        assertThat(eventProducer.getErrors(), hasSize(1));
        assertThat(eventProducer.getErrors().getFirst().getSessionId(), equalTo("unknown-session"));
        assertThat(eventProducer.getErrors().getFirst().getErrorMessage(), containsString("could not find the persisted session"));
    }

    @org.junit.jupiter.api.Test
    void invalidTestRunShouldAddUnexpectedError() {
        TestRun invalid = new TestRun().setTest(new Test().setId("invalid"));
        testRunner.run(new StartTestRun("session-last", invalid));

        assertThat(eventProducer.getNotifications(), hasSize(1));
        TestRunFinished notification = eventProducer.getNotifications().getFirst();
        assertThat(notification.getTestRunReport().getUnexpectedErrors(), is(not(empty())));
    }

    @org.junit.jupiter.api.Test
    void listenWithoutSessionDoesNothing() {
        StepRunReport report = new StepRunReport().setStepName("Any").setType("SIM");
        testRunner.listen(new StepRunFinished("missing", "test", "Any",
                new StepRun(firstStep, new ArrayList<>()), report));
        assertThat(eventProducer.getCommands(), empty());
        assertThat(eventProducer.getNotifications(), empty());
        assertThat(eventProducer.getRestored(), empty());
    }

    private static final class RecordingTestRunEventProducer implements TestRunEventProducer {

        private final List<StartStepRun> commands = new ArrayList<>();
        private final List<TestRunFinished> notifications = new ArrayList<>();
        private final List<RestoredStepRunFinished> restored = new ArrayList<>();
        private final List<Error> errors = new ArrayList<>();

        @Override
        public void command(StartStepRun startStepRun) {
            commands.add(startStepRun);
        }

        @Override
        public void notify(RestoredStepRunFinished restoredStepRunFinished, Runnable action) {
            restored.add(restoredStepRunFinished);
            action.run();
        }

        @Override
        public void notify(TestRunFinished testRunFinished) {
            notifications.add(testRunFinished);
        }

        @Override
        public void notify(Error error) {
            errors.add(error);
        }

        List<StartStepRun> getCommands() {
            return commands;
        }

        List<RestoredStepRunFinished> getRestored() {
            return restored;
        }

        List<TestRunFinished> getNotifications() {
            return notifications;
        }

        List<Error> getErrors() {
            return errors;
        }
    }
}
