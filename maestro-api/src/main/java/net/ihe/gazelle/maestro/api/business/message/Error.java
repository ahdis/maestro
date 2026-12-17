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

import net.ihe.gazelle.lang.Event;

import java.io.Serial;

/**
 * This class represents an error that occurred.
 */
@Event
public class Error implements Message {

    @Serial
    private static final long serialVersionUID = 5293052553818858297L;

    /**
     * The session id of the execution
     */
    private String sessionId;

    /**
     * The error message describing the failure
     */
    private String errorMessage;

    /**
     * Default constructor.
     */
    public Error() {
        // Default constructor
    }

    /**
     * Retrieves the session id of the execution.
     *
     * @return the session id, or {@code null} if no session id is set
     */
    public String getSessionId() {
        return sessionId;
    }

    /**
     * Sets the session id of the execution.
     *
     * @param sessionId the session id
     * @return this instance of RestoreError
     */
    public Error setSessionId(String sessionId) {
        this.sessionId = sessionId;
        return this;
    }

    /**
     * Retrieves the error message describing the failure.
     *
     * @return the error message, or {@code null} if no error message is set
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message describing the failure.
     *
     * @param errorMessage the error message
     * @return this instance of RestoreError
     */
    public Error setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        return this;
    }
}
