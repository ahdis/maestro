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

package net.ihe.gazelle.maestro.engine.business.stub;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.technical.dto.step.StepDTO;

import java.util.List;

import static net.ihe.gazelle.maestro.engine.business.stub.Instrumented4TestStepDefinition.REQUIRED_INPUT;
import static net.ihe.gazelle.maestro.engine.business.stub.Instrumented4TestStepDefinition.TEST_INPUT;
import static net.ihe.gazelle.maestro.engine.business.stub.Instrumented4TestStepDefinition.TYPE;

@JsonTypeName(TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Instrumented4TestStepDTO extends StepDTO {

    public Instrumented4TestStepDTO() {
        super(new Step().setType(TYPE));
    }

    @JsonCreator
    public Instrumented4TestStepDTO(
            @JsonProperty(value = REQUIRED_INPUT, required = true)
            String requiredInput,
            @JsonProperty(value = TEST_INPUT)
            String testInput
    ) {
        this();
        setRequiredInput(requiredInput);
        if (testInput != null) {
            setTestInput(testInput);
        }
    }

    public Instrumented4TestStepDTO(Step step) {
        super(step);
    }

    @Override
    public List<String> additionalPropertiesToIgnore() {
        return List.of(REQUIRED_INPUT, TEST_INPUT);
    }

    @JsonProperty(REQUIRED_INPUT)
    public String getRequiredInput() {
        return step.getPropertyValue(REQUIRED_INPUT);
    }

    public void setRequiredInput(String requiredInput) {
        step.addProperty(
                new StringProperty(REQUIRED_INPUT, requiredInput)
        );
    }

    @JsonProperty(TEST_INPUT)
    public String getTestInput() {
        return step.getOptionalPropertyValue(TEST_INPUT);
    }

    public void setTestInput(String testInput) {
        step.addProperty(
                new StringProperty(TEST_INPUT, testInput)
        );
    }
}
