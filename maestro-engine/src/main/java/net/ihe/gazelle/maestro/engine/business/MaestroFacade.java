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

import net.ihe.gazelle.errorhandling.business.UnexpectedError;
import net.ihe.gazelle.maestro.api.business.MaestroObserver;
import net.ihe.gazelle.maestro.api.business.message.*;
import net.ihe.gazelle.maestro.api.business.message.Error;
import net.ihe.gazelle.maestro.api.business.test.GradingMethod;
import net.ihe.gazelle.maestro.api.business.testreport.*;
import net.ihe.gazelle.maestro.api.business.testrun.TestRun;
import net.ihe.gazelle.maestro.api.business.testrun.TestRunValidator;
import net.ihe.gazelle.maestro.api.business.testrun.TestSuiteRun;
import net.ihe.gazelle.maestro.api.business.testrun.TestSuiteRunValidator;
import net.ihe.gazelle.maestro.engine.business.context.SessionStore;
import net.ihe.gazelle.security.business.acl.AccessControlList;
import net.ihe.gazelle.security.business.acl.AccessControlListBuilder;
import net.ihe.gazelle.servicemetadata.api.business.MetadataService;
import net.ihe.gazelle.servicemetadata.api.business.Service;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

/**
 * Facade for executing test runs and test suite runs using Maestro.
 * Manages session observers, validation, and event production.
 */
public class MaestroFacade {

    private final TestSuiteRunValidator testSuiteRunValidator = new TestSuiteRunValidator();
    private final TestRunValidator testRunValidator = new TestRunValidator();
    private final SessionStore<MaestroObserver> testRunObserverStore;
    private final SessionStore<MaestroObserver> testSuiteRunObserverStore;
    private final MaestroEventProducer maestroEventProducer;
    private final Service maestroService;

    /**
     * Creates a new {@code MaestroFacade} with the provided session stores, event producer, and metadata service.
     *
     * @param testRunObserverStore      the store for test run observers
     * @param testSuiteRunObserverStore the store for test suite run observers
     * @param maestroEventProducer      the event producer for Maestro commands
     * @param metadataService           the service providing metadata
     */
    public MaestroFacade(SessionStore<MaestroObserver> testRunObserverStore,
                         SessionStore<MaestroObserver> testSuiteRunObserverStore,
                         MaestroEventProducer maestroEventProducer,
                         MetadataService metadataService) {
        this.testRunObserverStore = testRunObserverStore;
        this.testSuiteRunObserverStore = testSuiteRunObserverStore;
        this.maestroEventProducer = maestroEventProducer;
        this.maestroService = metadataService.getMetadata();
    }

    /**
     * Executes a {@link TestSuiteRun} and registers the associated observer.
     *
     * @param startTestSuiteRun    the test suite run message
     * @param testSuiteRunObserver the observer for this test suite run
     */
    public void executeTestSuite(StartTestSuiteRun startTestSuiteRun, MaestroObserver testSuiteRunObserver) {
        TestSuiteRun testSuiteRun = startTestSuiteRun.getTestSuiteRun();
        if (testSuiteRun.getAccessControlList() == null) {
            testSuiteRun.setAccessControlList(new AccessControlList().setPublic(true));
        }
        testSuiteRunValidator.assertValid(testSuiteRun);
        String sessionId = UUID.randomUUID().toString();
        testSuiteRunObserverStore.putSession(sessionId, testSuiteRunObserver, startTestSuiteRun.getExpirationTimestamp().plusSeconds(30));
        maestroEventProducer.command(startTestSuiteRun
                .setSessionId(sessionId)
                .setTestSessionId(startTestSuiteRun.getTestSessionId())
        );
    }

    /**
     * Executes a {@link TestRun} and registers the associated observer.
     *
     * @param startTestRun     the test run message
     * @param testRunObserver  the observer for this test run
     */
    public void executeTest(StartTestRun startTestRun, MaestroObserver testRunObserver) {
        TestRun testRun = startTestRun.getTestRun();
        if (testRun.getAccessControlList() == null) {
            testRun.setAccessControlList(new AccessControlList().setPublic(true));
        }
        testRunValidator.assertValid(testRun);
        String sessionId = UUID.randomUUID().toString();
        testRunObserverStore.putSession(sessionId, testRunObserver, startTestRun.getExpirationTimestamp().plusSeconds(30));
        maestroEventProducer.command(startTestRun
                .setSessionId(sessionId)
                .setTestSessionId(startTestRun.getTestSessionId())
        );
    }

    /**
     * Restores a test run by registering the observer for the restore session and sending the restore
     * command to Maestro.
     *
     * @param restoreTestRun the restore command containing the session identifier, expiration timestamp,
     *                       and test run to restore
     * @param observer the observer to register for events related to the restored test run
     */
    public void restoreTestRun(RestoreTestRun restoreTestRun, MaestroObserver observer) {
        testRunObserverStore.putSession(
                restoreTestRun.getSessionId(),
                observer,
                restoreTestRun.getExpirationTimestamp().plusSeconds(30)
        );
        maestroEventProducer.command(restoreTestRun);
    }

    /**
     * Aborts the execution for the session identified by the given command, removes any registered
     * test run and test suite run observers for that session, and sends the abort command to Maestro.
     *
     * @param abortExecution the command containing the session identifier of the execution to abort
     */
    public void abortExecution(AbortExecution abortExecution) {
        testRunObserverStore.removeSession(abortExecution.getSessionId());
        testSuiteRunObserverStore.removeSession(abortExecution.getSessionId());
        maestroEventProducer.command(abortExecution);
    }

    /**
     * Notifies observers that a {@link SkipTestStep} event has occurred.
     *
     * @param skipTestStep the skip test step event
     */
    public void skipTestStep(SkipTestStep skipTestStep) {
        maestroEventProducer.command(skipTestStep);
    }

    /**
     * Notifies observers that a {@link StartTestRun} event has occurred.
     *
     * @param startTestRun the start test run event
     */
    public void listen(StartTestRun startTestRun) {
        getObserver(startTestRun.getSessionId())
                .ifPresent(observer -> observer.onTestRunStarted(
                        new TestRunStarted(startTestRun.getSessionId(), startTestRun.getTestRun().getTest().getId())
                ));
    }

    /**
     * Notifies observers that a {@link StartStepRun} event has occurred.
     *
     * @param startStepRun the start step run event
     */
    public void listen(StartStepRun startStepRun) {
        getObserver(startStepRun.getSessionId())
                .ifPresent(observer -> observer.onStepRunStarted(
                        new StepRunStarted(startStepRun.getTestId(), startStepRun.getStepRun().getName())
                ));
    }

    /**
     * Notifies observers that a {@link StepRunFinished} event has occurred.
     *
     * @param stepRunFinished the finished step run event
     */
    public void listen(StepRunFinished stepRunFinished) {
        getObserver(stepRunFinished.getSessionId())
                .ifPresent(observer -> observer.onStepRunFinished(stepRunFinished));
    }

    /**
     * Notifies observers that a {@link RestoredStepRunFinished} event has occurred.
     *
     * @param restoredStepRunFinished the restored step run finished event
     */
    public void listen(RestoredStepRunFinished restoredStepRunFinished) {
        getObserver(restoredStepRunFinished.getSessionId())
                .ifPresent(observer ->
                        restoredStepRunFinished
                                .getStepRunsFinished()
                                .forEach(observer::onStepRunFinished)
                );
    }

    /**
     * Notifies observers that a {@link TestRunFinished} event has occurred.
     *
     * @param testRunFinished the finished test run event
     */
    public void listen(TestRunFinished testRunFinished) {
        String sessionId = testRunFinished.getSessionId();
        Optional.ofNullable(testSuiteRunObserverStore.getSession(sessionId))
                .ifPresentOrElse(
                        obs -> obs.onTestRunFinished(testRunFinished),
                        () -> Optional.ofNullable(testRunObserverStore.getSession(sessionId))
                                .ifPresent(obs -> obs.onExecutionFinished(asExecutionFinished(testRunFinished)))
                );
    }

    /**
     * Notifies observers that a {@link TestSuiteRunFinished} event has occurred.
     *
     * @param testSuiteRunFinished the finished test suite run event
     */
    public void listen(TestSuiteRunFinished testSuiteRunFinished) {
        Optional.ofNullable(testSuiteRunObserverStore.getSession(testSuiteRunFinished.getSessionId()))
                .ifPresent(observer -> {
                    observer.onExecutionFinished(asExecutionFinished(testSuiteRunFinished));
                    testSuiteRunObserverStore.removeSession(testSuiteRunFinished.getSessionId());
                });
    }

    /**
     * Notifies observers that a {@link Error} event has occurred.
     *
     * @param error the restore error event
     */
    public void listen(Error error) {
        getObserver(error.getSessionId())
                .ifPresent(observer -> observer.onError(error));
    }

    /**
     * Returns the active observer for evidence recording in an existing session.
     *
     * @param sessionId the session identifier
     * @return the active observer for evidence recording in an existing session
     */
    public Optional<MaestroObserver> evidenceObserver(String sessionId) {
        return getObserver(sessionId);
    }

    private ExecutionFinished asExecutionFinished(TestRunFinished testRunFinished) {
        TestRun testRun = testRunFinished.getTestRun();
        TestReportBuilder testReportBuilder = new TestReportBuilder()
                .setTestService(getTestServiceBuilder())
                .setTestSessionId(testRunFinished.getTestSessionId())
                .setAccessControlList(new AccessControlListBuilder(testRun.getAccessControlList()))
                .setSystemsUnderTest(Optional.ofNullable(testRun.getSystemsUnderTest())
                        .orElse(Collections.emptyList())
                        .stream()
                        .map(SystemUnderTestBuilder::new)
                        .toList());
        testReportBuilder.setTestSuiteName(testRun.getTest().getName());
        addOnlyDONEResultError(testRun, testRunFinished.getTestRunReport());
        testReportBuilder.addTestRunReport(testRunFinished.getTestRunReport());
        TestReport testReport = testReportBuilder.build();
        return new ExecutionFinished(testRunFinished.getSessionId(), testRunFinished.getTestRun(), testReport);
    }

    private void addOnlyDONEResultError(TestRun testRun, TestRunReport testRunReport) {
        if (GradingMethod.AUTOMATED.equals(testRun.getTest().getGradingMethod())) {
            for (StepRunReport stepRunReport : testRunReport.getStepRunReports()) {
                if (!StepResult.DONE.equals(stepRunReport.getResult())) {
                    return;
                }
            }
            testRunReport.addUnexpectedError(new UnexpectedError()
                    .setName("Test with only DONE results error")
                    .setMessage("This test does not contain any step with a result from which a PASSED or FAILED conclusion can be drawn."));
        }
    }

    private ExecutionFinished asExecutionFinished(TestSuiteRunFinished testSuiteRunFinished) {
        TestReport testReport = buildGenericTestReport(testSuiteRunFinished.getTestSuiteRun())
                .setTestSessionId(testSuiteRunFinished.getTestSessionId())
                .addTestRunReports(testSuiteRunFinished.getTestRunReports())
                .build();
        return new ExecutionFinished(testSuiteRunFinished.getSessionId(), testSuiteRunFinished.getTestSuiteRun(), testReport);
    }

    private Optional<MaestroObserver> getObserver(String sessionId) {
        Optional<MaestroObserver> observer = Optional.ofNullable(testRunObserverStore.getSession(sessionId));
        if (observer.isEmpty()) {
            observer = Optional.ofNullable(testSuiteRunObserverStore.getSession(sessionId));
        }
        return observer;
    }

    private TestReportBuilder buildGenericTestReport(TestSuiteRun testSuiteRun) {
        TestReportBuilder testReportBuilder = new TestReportBuilder()
                .setTestService(getTestServiceBuilder())
                .setAccessControlList(new AccessControlListBuilder(testSuiteRun.getAccessControlList()))
                .setSystemsUnderTest(testSuiteRun.getSystemsUnderTest().stream().map(SystemUnderTestBuilder::new).toList());
        if (testSuiteRun.getTestSuite() != null) {
            testReportBuilder.setTestSuiteName(testSuiteRun.getTestSuite().getName());
        }
        return testReportBuilder;
    }

    private TestServiceBuilder getTestServiceBuilder() {
        return new TestServiceBuilder()
                .setDisclaimer(
                        "This Gazelle execution service is provided for technical compliance"
                            + " purposes only and does not constitute legal, medical, or regulatory"
                            + " advice.")
                .setServiceIdentification(
                        new EntityIdentificationBuilder()
                                .setName(maestroService.getName())
                                .setVersion(maestroService.getVersion()));
    }
}
