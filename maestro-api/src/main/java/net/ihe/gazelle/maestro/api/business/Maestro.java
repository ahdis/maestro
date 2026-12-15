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

package net.ihe.gazelle.maestro.api.business;

import net.ihe.gazelle.maestro.api.business.message.*;

/**
 * Maestro execution engine. It is used to run automated tests.
 */
public interface Maestro {

    /**
     * Executes a test suite.
     *
     * @param startTestSuiteRun the test suite to execute
     * @param observer          the observer that will receive execution updates
     */
    void executeTestSuite(StartTestSuiteRun startTestSuiteRun, MaestroObserver observer);

    /**
     * Executes a single test.
     *
     * @param startTestRun  the test to execute
     * @param observer      the observer that will receive execution updates
     */
    void executeTest(StartTestRun startTestRun, MaestroObserver observer);

    /**
     * Restores the specified test runs and resumes execution updates through the provided observer.
     *
     * @param restoreTestRun the information to restore the test run
     * @param observer the observer that will receive execution updates and interaction requests
     */
    void restoreTestRun(RestoreTestRun restoreTestRun, MaestroObserver observer);

    /**
     * Aborts an ongoing execution identified by the provided abort request.
     *
     * @param abortExecution the request containing the execution session to abort and related abort metadata
     */
    void abortExecution(AbortExecution abortExecution);

    /**
     * Skips the specified test step in an ongoing execution.
     *
     * @param skipTestStep the request identifying the session, run, test, and step to skip
     */
    void skipTestStep(SkipTestStep skipTestStep);
}
