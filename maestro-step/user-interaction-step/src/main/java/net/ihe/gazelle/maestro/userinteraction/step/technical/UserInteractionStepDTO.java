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

package net.ihe.gazelle.maestro.userinteraction.step.technical;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.property.SupportedInputsProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.test.SupportedInput;
import net.ihe.gazelle.maestro.api.technical.dto.test.StepDTO;
import net.ihe.gazelle.maestro.api.technical.dto.test.SupportedInputDTO;
import net.ihe.gazelle.maestro.userinteraction.step.business.UserInteractionStepDefinition;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;

import java.util.List;

@JsonTypeName(UserInteractionStepDefinition.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class UserInteractionStepDTO extends StepDTO {

    public UserInteractionStepDTO() {
        super(new Step());
    }

    public UserInteractionStepDTO(Step step) {
        super(step);
    }

    @JsonProperty(UserInteractionStepDefinition.INTERACTION_TITLE)
    public String getInteractionTitle() {
        return step.getPropertyValue(UserInteractionStepDefinition.INTERACTION_TITLE);
    }

    public void setInteractionTitle(String interactionTitle) {
        step.addProperty(
                new StringProperty(UserInteractionStepDefinition.INTERACTION_TITLE, interactionTitle)
        );
    }

    @JsonProperty(UserInteractionStepDefinition.MESSAGE)
    public String getMessage() {
        return step.getPropertyValue(UserInteractionStepDefinition.MESSAGE);
    }

    public void setMessage(String message) {
        step.addProperty(
                new StringProperty(UserInteractionStepDefinition.MESSAGE, message)
        );
    }

    @SuppressWarnings("rawtypes, unchecked")
    @JsonProperty(UserInteractionStepDefinition.INTERACTION_INPUTS)
    public List<SupportedInputDTO> getInteractionInputs() {
        return ((List<SupportedInput>) step.getPropertyValue(UserInteractionStepDefinition.INTERACTION_INPUTS))
                .stream()
                .map(SubTypingDTO::fromBusinessObject)
                .map(SupportedInputDTO.class::cast)
                .toList();
    }

    @SuppressWarnings("rawtypes")
    public void setInteractionInputs(List<SupportedInputDTO> interactionInputs) {
        step.addProperty(
                new SupportedInputsProperty(
                        UserInteractionStepDefinition.INTERACTION_INPUTS,
                        interactionInputs.stream()
                                .map(SupportedInputDTO::getBusinessObject)
                                .toList()
                )
        );
    }
}
