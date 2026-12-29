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
import net.ihe.gazelle.maestro.api.business.property.StringListProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(
        name = "GradingStep",
        description = "A Grading Step is a manual step used to give a final grading to a test."
)
@JsonTypeName(GradingStepDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class GradingStepDTO extends StepDTO {

    public static final String TYPE = "GRADING";
    private static final String CRITERIA = "criteria";

    public GradingStepDTO() {
        super(new Step().setType(TYPE));
    }

    @JsonCreator
    public GradingStepDTO(
            @JsonProperty(value = CRITERIA)
            List<String> criteria
    ) {
        this();
        if (criteria != null) {
            setCriteria(criteria);
        }
    }

    public GradingStepDTO(Step step) {
        super(step);
    }

    @Override
    public List<String> additionalPropertiesToIgnore() {
        return List.of(CRITERIA);
    }

    @Schema(
            name = CRITERIA,
            description = "A list of acceptance criterion that represents what shall be verified to grade the test."
    )
    @JsonProperty(CRITERIA)
    public List<String> getCriteria() {
        return step.getOptionalPropertyValue(CRITERIA);
    }

    public void setCriteria(List<String> criteria) {
        step.addProperty(
                new StringListProperty(CRITERIA, criteria)
        );
    }
}
