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

import java.io.Serial;

/**
 * Represents a message for skipping test step.
 */
@Command
public class SkipTestStep implements Message {

    @Serial
    private static final long serialVersionUID = -7245530738611109388L;

    /**
     * The session identifier associated with this message.
     */
    private String sessionId;

    /**
     * The run identifier associated with this message.
     */
    private Integer runId;

    /**
     * The id of the test associated with this message.
     */
    private String testId;

    /**
     * Name of the step associated with the evidence addition message.
     */
    private String stepName;

    /**
     * Default constructor.
     */
    public SkipTestStep() {
        // Default constructor
    }

    /**
     * Retrieves the session identifier associated with this skip test step message.
     *
     * @return the session identifier.
     */
    public String getSessionId() {
        return sessionId;
    }

    /**
     * Sets the session identifier associated with this skip test step message.
     *
     * @param sessionId the session identifier.
     * @return this skip test step message.
     */
    public SkipTestStep setSessionId(String sessionId) {
        this.sessionId = sessionId;
        return this;
    }

    /**
     * Retrieves the run identifier associated with this skip test step message.
     *
     * @return the run identifier.
     */
    public Integer getRunId() {
        return runId;
    }

    /**
     * Sets the run identifier associated with this skip test step message.
     *
     * @param runId the run identifier.
     * @return this skip test step message.
     */
    public SkipTestStep setRunId(Integer runId) {
        this.runId = runId;
        return this;
    }

    /**
     * Retrieves the test identifier associated with this skip test step message.
     *
     * @return the test identifier.
     */
    public String getTestId() {
        return testId;
    }

    /**
     * Sets the test identifier associated with this skip test step message.
     *
     * @param testId the test identifier.
     * @return this skip test step message.
     */
    public SkipTestStep setTestId(String testId) {
        this.testId = testId;
        return this;
    }

    /**
     * Retrieves the step name associated with this skip test step message.
     *
     * @return the step name.
     */
    public String getStepName() {
        return stepName;
    }

    /**
     * Sets the step name associated with this skip test step message.
     *
     * @param stepName the step name.
     * @return this skip test step message.
     */
    public SkipTestStep setStepName(String stepName) {
        this.stepName = stepName;
        return this;
    }
}
