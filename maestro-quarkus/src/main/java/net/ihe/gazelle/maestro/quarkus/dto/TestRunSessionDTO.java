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

package net.ihe.gazelle.maestro.quarkus.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import net.ihe.gazelle.maestro.api.technical.dto.message.PutEvidenceDTO;
import net.ihe.gazelle.maestro.api.technical.dto.property.PropertyDTO;
import net.ihe.gazelle.maestro.api.technical.dto.report.StepRunReportDTO;
import net.ihe.gazelle.maestro.api.technical.dto.testrun.TestRunDTO;
import net.ihe.gazelle.maestro.engine.business.context.TestRunSession;
import net.ihe.gazelle.modelmarshaller.technical.dto.DTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;

import java.time.Instant;
import java.util.List;

/**
 * DTO for test run session.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
        "testSessionId",
        "testRun",
        "liveOutputs",
        "context",
        "stepCursor",
        "stepReports",
        "evidences",
        "expirationTimestamp"
})
public class TestRunSessionDTO implements DTO<TestRunSession> {

    @JsonIgnore
    private final TestRunSession testRunSession;

    /**
     * Default constructor.
     */
    public TestRunSessionDTO() {
        this(new TestRunSession());
    }

    /**
     * Creates a DTO for the specified test run session.
     *
     * @param testRunSession the test run session to associate with this DTO
     */
    public TestRunSessionDTO(TestRunSession testRunSession) {
        this.testRunSession = testRunSession;
    }

    /**
     * Retrieves the identifier of the associated test session.
     *
     * @return the test session identifier
     */
    @JsonProperty("testSessionId")
    public String getTestSessionId() {
        return testRunSession.getTestSessionId();
    }

    /**
     * Sets the identifier of the associated test session.
     *
     * @param testSessionId the test session identifier to set
     */
    public void setTestSessionId(String testSessionId) {
        testRunSession.setTestSessionId(testSessionId);
    }

    /**
     * Retrieves the test run associated with this test run session.
     *
     * @return the test run
     */
    @JsonProperty("testRun")
    public TestRunDTO getTestRun() {
        return new TestRunDTO(testRunSession.getTestRun());
    }

    /**
     * Sets the test run associated with this test run session.
     *
     * @param testRun the test run to set
     */
    public void setTestRun(TestRunDTO testRun) {
        testRunSession.setTestRun(testRun.getBusinessObject());
    }

    /**
     * Indicates whether live outputs are enabled for this test run session.
     *
     * @return {@code true} if live outputs are enabled, {@code false} otherwise
     */
    @JsonProperty("liveOutputs")
    public boolean getLiveOutputs() {
        return testRunSession.isLiveOutputs();
    }

    /**
     * Sets whether live outputs are enabled for this test run session.
     *
     * @param liveOutputs {@code true} to enable live outputs, {@code false} to disable it
     */
    public void setLiveOutputs(boolean liveOutputs) {
        testRunSession.setLiveOutputs(liveOutputs);
    }

    /**
     * Retrieves the context associated with this test run session.
     *
     * @return the context
     */
    @SuppressWarnings("rawtypes")
    @JsonProperty("context")
    public List<PropertyDTO> getContext() {
        return testRunSession.getContext().stream()
                .map(SubTypingDTO::fromBusinessObject)
                .map(PropertyDTO.class::cast)
                .toList();
    }

    /**
     * Sets the context properties associated with this test run session.
     *
     * @param context the list of property DTOs representing the context to set
     */
    @SuppressWarnings("rawtypes")
    public void setContext(List<PropertyDTO> context) {
        testRunSession.setContext(
                context.stream()
                        .map(PropertyDTO::getBusinessObject)
                        .toList()
        );
    }

    /**
     * Retrieves the current step cursor index associated with this test run session.
     *
     * @return the current step cursor index
     */
    @JsonProperty("stepCursor")
    public int getStepCursor() {
        return testRunSession.currentStepIndex();
    }

    /**
     * Sets the current step cursor index associated with this test run session.
     *
     * @param stepCursor the current step cursor index to set
     */
    public void setStepCursor(int stepCursor) {
        testRunSession.setStepCursor(stepCursor);
    }

    /**
     * Retrieves the list of step run reports associated with this test run session.
     *
     * @return the list of step run reports
     */
    @JsonProperty("stepReports")
    public List<StepRunReportDTO> getStepReports() {
        return testRunSession.getStepReports().stream()
                .map(StepRunReportDTO::new)
                .toList();
    }

    /**
     * Sets the list of step run reports associated with this test run session.
     *
     * @param stepReports the list of step run reports to set
     */
    public void setStepReports(List<StepRunReportDTO> stepReports) {
        testRunSession.setStepReports(
                stepReports.stream()
                        .map(StepRunReportDTO::getBusinessObject)
                        .toList()
        );
    }

    /**
     * Retrieves the evidences associated with this test run session as DTOs.
     *
     * @return the list of evidence DTOs for the test run session
     */
    @JsonProperty("evidences")
    public List<PutEvidenceDTO> getEvidences() {
        return testRunSession.getEvidences().stream()
                .map(PutEvidenceDTO::new)
                .toList();
    }

    /**
     * Sets the evidences associated with this test run session.
     *
     * @param evidences the list of evidence DTOs to set
     */
    public void setEvidences(List<PutEvidenceDTO> evidences) {
        testRunSession.setEvidences(
                evidences.stream()
                        .map(PutEvidenceDTO::getBusinessObject)
                        .toList()
        );
    }

    /**
     * Retrieves the expiration timestamp associated with this test run session.
     *
     * @return the expiration timestamp as a string in ISO 8601 format
     */
    @JsonProperty("expirationTimestamp")
    public String getExpirationTimestamp() {
        if (testRunSession.getExpirationTimestamp() != null) {
            return testRunSession.getExpirationTimestamp().toString();
        } else {
            return null;
        }
    }

    /**
     * Sets the expiration timestamp associated with this test run session.
     *
     * @param expirationTimestamp the expiration timestamp as a string in ISO 8601 format
     */
    public void setExpirationTimestamp(String expirationTimestamp) {
        if (expirationTimestamp != null) {
            testRunSession.setExpirationTimestamp(
                    Instant.parse(expirationTimestamp)
            );
        }
    }

    @Override
    public TestRunSession getBusinessObject() {
        return testRunSession;
    }
}
