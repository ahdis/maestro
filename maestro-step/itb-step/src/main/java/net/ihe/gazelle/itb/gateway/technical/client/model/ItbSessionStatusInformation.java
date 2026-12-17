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

package net.ihe.gazelle.itb.gateway.technical.client.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * ITB status info returned for a session.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ItbSessionStatusInformation {

    private String session;
    private Boolean completed;
    private String report;
    private List<String> logs;

    /**
     * Default constructor.
     */
    public ItbSessionStatusInformation() {
        // Default constructor
    }

    /**
     * Gets the session identifier.
     *
     * @return the session identifier
     */
    public String getSession() {
        return session;
    }

    /**
     * Sets the session identifier.
     *
     * @param session the session identifier
     * @return the ItbSessionStatusInformation instance for method chaining
     */
    public ItbSessionStatusInformation setSession(String session) {
        this.session = session;
        return this;
    }

    /**
     * Gets whether the session has completed.
     *
     * @return true if the session has completed, false if it has not, or null if the completion status is unknown
     */
    public Boolean getCompleted() {
        return completed;
    }

    /**
     * Sets whether the session has completed.
     *
     * @param completed true if the session has completed, false if it has not, or null if the completion status is unknown
     * @return the ItbSessionStatusInformation instance for method chaining
     */
    public ItbSessionStatusInformation setCompleted(Boolean completed) {
        this.completed = completed;
        return this;
    }

    /**
     * Gets the report associated with the session status.
     *
     * @return the session report
     */
    public String getReport() {
        return report;
    }

    /**
     * Sets the report associated with the session status.
     *
     * @param report the session report
     * @return the ItbSessionStatusInformation instance for method chaining
     */
    public ItbSessionStatusInformation setReport(String report) {
        this.report = report;
        return this;
    }

    /**
     * Gets the log entries associated with the session status.
     *
     * @return the session log entries
     */
    public List<String> getLogs() {
        return logs;
    }

    /**
     * Sets the log entries associated with the session status.
     *
     * @param logs the session log entries
     * @return the ItbSessionStatusInformation instance for method chaining
     */
    public ItbSessionStatusInformation setLogs(List<String> logs) {
        this.logs = logs;
        return this;
    }
}
