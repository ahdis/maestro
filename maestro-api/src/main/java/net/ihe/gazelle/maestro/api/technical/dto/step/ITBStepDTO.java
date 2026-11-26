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

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;

@JsonTypeName(ITBStepDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ITBStepDTO extends StepDTO {

    public static final String TYPE = "ITB";

    public ITBStepDTO() {
        super(new Step().setType(TYPE));
    }

    public ITBStepDTO(Step step) {
        super(step);
    }

    @JsonProperty("testCase")
    public String getTestCase() {
        return step.getPropertyValue("testCase");
    }

    public void setTestCase(String testCase) {
        step.addProperty(
                new StringProperty("testCase", testCase)
        );
    }

    @JsonProperty("actorID")
    public String getActorId() {
        return step.getPropertyValue("actorID");
    }

    public void setActorId(String actorId) {
        step.addProperty(
                new StringProperty("actorID", actorId)
        );
    }

    @JsonProperty("executionMode")
    public String getExecutionMode() {
        return step.getPropertyValue("executionMode");
    }

    public void setExecutionMode(String executionMode) {
        step.addProperty(
                new StringProperty("executionMode", executionMode)
        );
    }

    @JsonProperty("itbPayloadMode")
    public String getItbPayloadMode() {
        return step.getPropertyValue("itbPayloadMode");
    }

    public void setItbPayloadMode(String itbPayloadMode) {
        step.addProperty(
                new StringProperty("itbPayloadMode", itbPayloadMode)
        );
    }
}
