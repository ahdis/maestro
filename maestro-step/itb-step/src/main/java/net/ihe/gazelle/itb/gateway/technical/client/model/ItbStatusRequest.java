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
 * ITB status request payload.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ItbStatusRequest {

    private List<String> session;
    private Boolean withLogs;
    private Boolean withReports;

    /**
     * Default constructor.
     */
    public ItbStatusRequest() {
        // Default constructor.
    }

    /**
     * Returns the session identifiers included in the ITB status request.
     *
     * @return the list of session identifiers
     */
    public List<String> getSession() {
        return session;
    }

    /**
     * Sets the session identifiers included in the ITB status request.
     *
     * @param session the list of session identifiers
     * @return this request instance
     */
    public ItbStatusRequest setSession(List<String> session) {
        this.session = session;
        return this;
    }

    /**
     * Returns whether logs should be included in the ITB status response.
     *
     * @return true if logs should be included, false if they should be excluded, or null if unspecified
     */
    public Boolean getWithLogs() {
        return withLogs;
    }

    /**
     * Sets whether logs should be included in the ITB status response.
     *
     * @param withLogs true to include logs, false to exclude them, or null to leave unspecified
     * @return this request instance
     */
    public ItbStatusRequest setWithLogs(Boolean withLogs) {
        this.withLogs = withLogs;
        return this;
    }

    /**
     * Returns whether reports should be included in the ITB status response.
     *
     * @return true if reports should be included, false if they should be excluded, or null if unspecified
     */
    public Boolean getWithReports() {
        return withReports;
    }

    /**
     * Sets whether reports should be included in the ITB status response.
     *
     * @param withReports true to include reports, false to exclude them, or null to leave unspecified
     * @return this request instance
     */
    public ItbStatusRequest setWithReports(Boolean withReports) {
        this.withReports = withReports;
        return this;
    }
}
