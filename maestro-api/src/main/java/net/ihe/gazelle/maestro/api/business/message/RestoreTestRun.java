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

package net.ihe.gazelle.maestro.api.business.message;

import net.ihe.gazelle.lang.Command;
import net.ihe.gazelle.maestro.api.business.testrun.TestRun;

import java.io.Serial;
import java.time.Instant;

/**
 * Represents a request to restore a list of test runs.
 */
@Command
public class RestoreTestRun implements Message {

    @Serial
    private static final long serialVersionUID = -6233714991014922261L;

    /**
     * The session id of the execution
     */
    private String sessionId;

    /**
     * The name of the last step finished
     */
    private String lastFinishedStepName;

    /**
     * The expiration timestamp of the execution
     */
    private Instant expirationTimestamp;

    /**
     * The test run to be restored
     */
    private TestRun testRun;

    /**
     * Default constructor.
     */
    public RestoreTestRun() {
        // Default constructor
    }

    /**
     * Retrieves the session ID associated with the aborted execution.
     *
     * @return the session ID as a string, or null if no session ID is set.
     */
    public String getSessionId() {
        return sessionId;
    }

    /**
     * Sets the session ID associated with the aborted execution.
     *
     * @param sessionId the session ID to set
     * @return this RestoreTestRun instance, for method chaining
     */
    public RestoreTestRun setSessionId(String sessionId) {
        this.sessionId = sessionId;
        return this;
    }

    /**
     * Retrieves the name of the last step executed.
     *
     * @return the name of the last step executed, or {@code null} if no last step name is set
     */
    public String getLastFinishedStepName() {
        return lastFinishedStepName;
    }

    /**
     * Sets the name of the last step executed.
     *
     * @param lastFinishedStepName the name of the last step executed
     * @return this RestoreTestRun instance, for method chaining
     */
    public RestoreTestRun setLastFinishedStepName(String lastFinishedStepName) {
        this.lastFinishedStepName = lastFinishedStepName;
        return this;
    }

    /**
     * Retrieves the expiration timestamp of the execution.
     *
     * @return the expiration timestamp, or {@code null} if no expiration timestamp is set
     */
    public Instant getExpirationTimestamp() {
        return expirationTimestamp;
    }

    /**
     * Sets the expiration timestamp of the execution.
     *
     * @param expirationTimestamp the expiration timestamp to set
     * @return this RestoreTestRun instance, for method chaining
     */
    public RestoreTestRun setExpirationTimestamp(Instant expirationTimestamp) {
        this.expirationTimestamp = expirationTimestamp;
        return this;
    }

    /**
     * Retrieves the test run to be restored.
     *
     * @return the test run to be restored, or {@code null} if no test run is set
     */
    public TestRun getTestRun() {
        return testRun;
    }

    /**
     * Sets the test run to be restored.
     *
     * @param testRun the test run to set
     * @return this RestoreTestRun instance, for method chaining
     */
    public RestoreTestRun setTestRun(TestRun testRun) {
        this.testRun = testRun;
        return this;
    }
}
