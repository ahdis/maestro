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
import java.time.Instant;

/**
 * Represents a message indicating that the execution has been aborted.
 */
@Command
public class AbortExecution implements Message {

    @Serial
    private static final long serialVersionUID = -5998464549114637796L;

    /**
     * The session id of the execution
     */
    private String sessionId;

    /**
     * The id of the user who graded the test
     */
    private String userId;

    /**
     * The date time of the grading
     */
    private Instant dateTime;

    /**
     * Default constructor.
     */
    public AbortExecution() {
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
     * @return this AbortExecution instance, for method chaining
     */
    public AbortExecution setSessionId(String sessionId) {
        this.sessionId = sessionId;
        return this;
    }

    /**
     * Retrieves the ID of the user who graded the test.
     *
     * @return the user ID as a string, or null if no user ID is set
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Sets the ID of the user who graded the test.
     *
     * @param userId the user ID to set
     * @return this AbortExecution instance, for method chaining
     */
    public AbortExecution setUserId(String userId) {
        this.userId = userId;
        return this;
    }

    /**
     * Retrieves the date and time of the grading.
     *
     * @return the grading date and time as an {@code Instant}, or null if no date and time is set
     */
    public Instant getDateTime() {
        return dateTime;
    }

    /**
     * Sets the date and time of the grading.
     *
     * @param dateTime the grading date and time to set
     * @return this AbortExecution instance, for method chaining
     */
    public AbortExecution setDateTime(Instant dateTime) {
        this.dateTime = dateTime;
        return this;
    }
}
