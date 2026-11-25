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

package net.ihe.gazelle.maestro.itb.step.technical;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.technical.dto.test.StepDTO;
import net.ihe.gazelle.maestro.itb.step.business.ItbStepDefinition;

@JsonTypeName(ItbStepDefinition.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ITBStepDTO extends StepDTO {

    public ITBStepDTO() {
        super(new Step());
    }

    public ITBStepDTO(Step step) {
        super(step);
    }

    @JsonProperty(ItbStepDefinition.TEST_CASE)
    public String getTestCase() {
        return step.getPropertyValue(ItbStepDefinition.TEST_CASE);
    }

    public void setTestCase(String testCase) {
        step.addProperty(
                new StringProperty(ItbStepDefinition.TEST_CASE, testCase)
        );
    }

    @JsonProperty(ItbStepDefinition.ACTOR_ID)
    public String getActorId() {
        return step.getPropertyValue(ItbStepDefinition.ACTOR_ID);
    }

    public void setActorId(String actorId) {
        step.addProperty(
                new StringProperty(ItbStepDefinition.ACTOR_ID, actorId)
        );
    }

    @JsonProperty(ItbStepDefinition.EXECUTION_MODE)
    public String getExecutionMode() {
        return step.getPropertyValue(ItbStepDefinition.EXECUTION_MODE);
    }

    public void setExecutionMode(String executionMode) {
        step.addProperty(
                new StringProperty(ItbStepDefinition.EXECUTION_MODE, executionMode)
        );
    }

    @JsonProperty(ItbStepDefinition.ITB_PAYLOAD_MODE)
    public String getItbPayloadMode() {
        return step.getPropertyValue(ItbStepDefinition.ITB_PAYLOAD_MODE);
    }

    public void setItbPayloadMode(String itbPayloadMode) {
        step.addProperty(
                new StringProperty(ItbStepDefinition.ITB_PAYLOAD_MODE, itbPayloadMode)
        );
    }
}
