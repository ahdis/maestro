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
        name = "AssertContains",
        description = "A step for assertion that checks if the actual value contains the expected value."
)
@JsonTypeName(AssertContainsStepDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class AssertContainsStepDTO extends StepDTO {

    public static final String TYPE = "ASSERT_CONTAINS";
    private static final String EXPECTED = "expected";
    private static final String ACTUAL = "actual";

    public AssertContainsStepDTO() {
        super(new Step().setType(TYPE));
    }

    @JsonCreator
    public AssertContainsStepDTO(
            @JsonProperty(value = EXPECTED, required = true)
            String expected,
            @JsonProperty(value = ACTUAL, required = true)
            String actual
    ) {
        this();
        setExpected(expected);
        setActual(actual);
    }

    public AssertContainsStepDTO(Step step) {
        super(step);
    }

    @Override
    public List<String> additionalPropertiesToIgnore() {
        return List.of(EXPECTED, ACTUAL);
    }

    @Schema(
            name = EXPECTED,
            description = "The expected value to be contained in the actual value."
    )
    @JsonProperty(EXPECTED)
    public String getExpected() {
        return step.getPropertyValue(EXPECTED);
    }

    public void setExpected(String expected) {
        step.addProperty(
                new StringProperty(EXPECTED, expected)
        );
    }

    @Schema(
            name = ACTUAL,
            description = "The actual value to be checked for containment."
    )
    @JsonProperty(ACTUAL)
    public String getActual() {
        return step.getPropertyValue(ACTUAL);
    }

    public void setActual(String actual) {
        step.addProperty(
                new StringProperty(ACTUAL, actual)
        );
    }
}
