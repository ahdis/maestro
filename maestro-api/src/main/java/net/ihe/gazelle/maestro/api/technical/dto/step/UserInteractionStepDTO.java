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
import net.ihe.gazelle.maestro.api.business.property.SupportedInputsProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.test.SupportedInput;
import net.ihe.gazelle.maestro.api.technical.dto.test.SupportedInputDTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;

import java.util.List;

@JsonTypeName(UserInteractionStepDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class UserInteractionStepDTO extends StepDTO {

    public static final String TYPE = "USER_INTERACTION";

    public UserInteractionStepDTO() {
        super(new Step().setType(TYPE));
    }

    public UserInteractionStepDTO(Step step) {
        super(step);
    }

    @JsonProperty("interactionTitle")
    public String getInteractionTitle() {
        return step.getPropertyValue("interactionTitle");
    }

    public void setInteractionTitle(String interactionTitle) {
        step.addProperty(
                new StringProperty("interactionTitle", interactionTitle)
        );
    }

    @JsonProperty("message")
    public String getMessage() {
        return step.getPropertyValue("message");
    }

    public void setMessage(String message) {
        step.addProperty(
                new StringProperty("message", message)
        );
    }

    @SuppressWarnings("rawtypes, unchecked")
    @JsonProperty("interactionInputs")
    public List<SupportedInputDTO> getInteractionInputs() {
        return ((List<SupportedInput>) step.getPropertyValue("interactionInputs"))
                .stream()
                .map(SubTypingDTO::fromBusinessObject)
                .map(SupportedInputDTO.class::cast)
                .toList();
    }

    @SuppressWarnings("rawtypes")
    public void setInteractionInputs(List<SupportedInputDTO> interactionInputs) {
        step.addProperty(
                new SupportedInputsProperty(
                        "interactionInputs",
                        interactionInputs.stream()
                                .map(SupportedInputDTO::getBusinessObject)
                                .toList()
                )
        );
    }
}
