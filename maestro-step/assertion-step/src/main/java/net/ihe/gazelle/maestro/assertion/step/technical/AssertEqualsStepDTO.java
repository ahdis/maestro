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

package net.ihe.gazelle.maestro.assertion.step.technical;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.technical.dto.test.StepDTO;
import net.ihe.gazelle.maestro.assertion.step.business.equals.AssertEqualsStepDefinition;

@JsonTypeName(AssertEqualsStepDefinition.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class AssertEqualsStepDTO extends StepDTO {

    public AssertEqualsStepDTO() {
        super(new Step());
    }

    public AssertEqualsStepDTO(Step step) {
        super(step);
    }

    @JsonProperty(AssertEqualsStepDefinition.EXPECTED)
    public String getExpected() {
        return step.getPropertyValue(AssertEqualsStepDefinition.EXPECTED);
    }

    public void setExpected(String expected) {
        step.addProperty(
                new StringProperty(AssertEqualsStepDefinition.EXPECTED, expected)
        );
    }

    @JsonProperty(AssertEqualsStepDefinition.ACTUAL)
    public String getActual() {
        return step.getPropertyValue(AssertEqualsStepDefinition.ACTUAL);
    }

    public void setActual(String actual) {
        step.addProperty(
                new StringProperty(AssertEqualsStepDefinition.ACTUAL, actual)
        );
    }
}
