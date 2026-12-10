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

package net.ihe.gazelle.maestro.api.technical.dto.message;

import com.fasterxml.jackson.annotation.*;
import net.ihe.gazelle.maestro.api.business.message.SkipTestStep;
import net.ihe.gazelle.oidc.common.technical.dto.SecuredMessageDTO;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
        name = "SkipTestStep",
        description = "Message sent when a step is skipped."
)
@JsonTypeName(SkipTestStepDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "type",
        "maestroSessionId",
        "runId",
        "testId",
        "stepName"
})
public class SkipTestStepDTO extends MessageDTO<SkipTestStep> implements SecuredMessageDTO {

    @JsonIgnore
    public static final String TYPE = "SKIP_TEST_STEP";

    private final String authorization;

    public SkipTestStepDTO() {
        this(new SkipTestStep(), "");
    }

    public SkipTestStepDTO(SkipTestStep message) {
        this(message, "");
    }

    public SkipTestStepDTO(SkipTestStep message, String authorization) {
        super(message);
        this.authorization = authorization;
    }

    @Schema(
            name = "maestroSessionId",
            description = "The id of the maestro execution session where this step is skipped."
    )
    @JsonProperty("maestroSessionId")
    public String getMaestroSessionId() {
        return message.getSessionId();
    }

    public void setMaestroSessionId(String sessionId) {
        message.setSessionId(sessionId);
    }

    @Schema(
            name = "runId",
            description = "The id of the test run execution where this step is skipped."
    )
    @JsonProperty("runId")
    public Integer getRunId() {
        return message.getRunId();
    }

    public void setRunId(Integer runId) {
        message.setRunId(runId);
    }

    @Schema(
            name = "testId",
            description = "The id of the test where this step is skipped."
    )
    @JsonProperty("testId")
    public String getTestId() {
        return message.getTestId();
    }

    public void setTestId(String testId) {
        message.setTestId(testId);
    }

    @Schema(
            name = "stepName",
            description = "The name of the step where this evidence is added."
    )
    @JsonProperty("stepName")
    public String getStepName() {
        return message.getStepName();
    }

    public void setStepName(String stepId) {
        message.setStepName(stepId);
    }

    @Override
    public Class<SkipTestStep> getBusinessObjectClass() {
        return SkipTestStep.class;
    }

    @Override
    public String getAuthorization() {
        return authorization;
    }
}
