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

package net.ihe.gazelle.maestro.api.technical.dto.step;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(
        name = "ITBStep",
        description = "An ITB Step is an automated step used to execute a test in ITB."
)
@JsonTypeName(ITBStepDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ITBStepDTO extends StepDTO {

    public static final String TYPE = "ITB";
    private static final String TEST_CASE = "testCase";
    private static final String ACTOR_ID = "actorID";
    private static final String EXECUTION_MODE = "executionMode";
    private static final String ITB_PAYLOAD_MODE = "itbPayloadMode";

    public ITBStepDTO() {
        super(new Step().setType(TYPE));
    }

    @JsonCreator
    public ITBStepDTO(
            @JsonProperty(value = TEST_CASE, required = true)
            String testCase,
            @JsonProperty(value = ACTOR_ID, required = true)
            String actorId,
            @JsonProperty(EXECUTION_MODE)
            String executionMode,
            @JsonProperty(ITB_PAYLOAD_MODE)
            String itbPayloadMode
    ) {
        this();
        setTestCase(testCase);
        setActorId(actorId);
        if (executionMode != null) {
            setExecutionMode(executionMode);
        }
        if (itbPayloadMode != null) {
            setItbPayloadMode(itbPayloadMode);
        }
    }

    public ITBStepDTO(Step step) {
        super(step);
    }

    @Override
    public List<String> additionalPropertiesToIgnore() {
        return List.of(TEST_CASE, ACTOR_ID, EXECUTION_MODE, ITB_PAYLOAD_MODE);
    }

    @Schema(
            name = TEST_CASE,
            description = "The name of the test case to execute in ITB."
    )
    @JsonProperty(TEST_CASE)
    public String getTestCase() {
        return step.getPropertyValue(TEST_CASE);
    }

    public void setTestCase(String testCase) {
        step.addProperty(
                new StringProperty(TEST_CASE, testCase)
        );
    }

    @Schema(
            name = TEST_CASE,
            description = "The ID of the actor of the test."
    )
    @JsonProperty(ACTOR_ID)
    public String getActorId() {
        return step.getPropertyValue(ACTOR_ID);
    }

    public void setActorId(String actorId) {
        step.addProperty(
                new StringProperty(ACTOR_ID, actorId)
        );
    }

    @Schema(
            name = TEST_CASE,
            description = "The execution mode of the test, either synchronous or asynchronous mode."
    )
    @JsonProperty(EXECUTION_MODE)
    public String getExecutionMode() {
        return step.getOptionalPropertyValue(EXECUTION_MODE);
    }

    public void setExecutionMode(String executionMode) {
        step.addProperty(
                new StringProperty(EXECUTION_MODE, executionMode)
        );
    }

    @Schema(
            name = ITB_PAYLOAD_MODE,
            description = "The payload mode of the test, either Flat or User input flat mode."
    )
    @JsonProperty(ITB_PAYLOAD_MODE)
    public String getItbPayloadMode() {
        return step.getOptionalPropertyValue(ITB_PAYLOAD_MODE);
    }

    public void setItbPayloadMode(String itbPayloadMode) {
        step.addProperty(
                new StringProperty(ITB_PAYLOAD_MODE, itbPayloadMode)
        );
    }
}
