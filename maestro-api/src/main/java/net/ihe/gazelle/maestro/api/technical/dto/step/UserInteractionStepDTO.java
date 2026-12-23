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
import java.util.Collections;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.property.SupportedInputsProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.test.SupportedInput;
import net.ihe.gazelle.maestro.api.technical.dto.test.SupportedInputDTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(
        name = "UserInteractionStep",
        description = "A User Interaction Step is a manual step used ask the user to do some external actions."
)
@JsonTypeName(UserInteractionStepDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class UserInteractionStepDTO extends StepDTO {

    public static final String TYPE = "USER_INTERACTION";
    private static final String INTERACTION_TITLE = "interactionTitle";
    private static final String MESSAGE = "message";
    private static final String INTERACTION_INPUTS = "interactionInputs";

    public UserInteractionStepDTO() {
        super(new Step().setType(TYPE));
    }

    @SuppressWarnings("rawtypes")
    @JsonCreator
    public UserInteractionStepDTO(
            @JsonProperty(value = INTERACTION_TITLE, required = true)
            String interactionTitle,
            @JsonProperty(value = MESSAGE, required = true)
            String message,
            @JsonProperty(INTERACTION_INPUTS)
            List<SupportedInputDTO> interactionInputs
    ) {
        this();
        setInteractionTitle(interactionTitle);
        setMessage(message);
        if (interactionInputs != null) {
            setInteractionInputs(interactionInputs);
        }
    }

    public UserInteractionStepDTO(Step step) {
        super(step);
    }

    @Override
    public List<String> additionalPropertiesToIgnore() {
        return List.of(INTERACTION_TITLE, MESSAGE, INTERACTION_INPUTS);
    }

    @Schema(
            name = INTERACTION_TITLE,
            description = "The title of the user interaction."
    )
    @JsonProperty(INTERACTION_TITLE)
    public String getInteractionTitle() {
        return step.getPropertyValue(INTERACTION_TITLE);
    }

    public void setInteractionTitle(String interactionTitle) {
        step.addProperty(
                new StringProperty(INTERACTION_TITLE, interactionTitle)
        );
    }

    @Schema(
            name = MESSAGE,
            description = "The description of the user interaction."
    )
    @JsonProperty(MESSAGE)
    public String getMessage() {
        return step.getPropertyValue(MESSAGE);
    }

    public void setMessage(String message) {
        step.addProperty(
                new StringProperty(MESSAGE, message)
        );
    }

    @SuppressWarnings("rawtypes")
    @Schema(
            name = INTERACTION_INPUTS,
            description = "The list of supported inputs of the user interaction."
    )
    @JsonProperty(INTERACTION_INPUTS)
    public List<SupportedInputDTO> getInteractionInputs() {
        List<SupportedInput> inputs = step.getOptionalPropertyValue(INTERACTION_INPUTS);
        if (inputs != null) {
            return inputs.stream()
                    .map(SubTypingDTO::fromBusinessObject)
                    .map(SupportedInputDTO.class::cast)
                    .toList();
        }
        return Collections.emptyList();
    }

    @SuppressWarnings("rawtypes")
    public void setInteractionInputs(List<SupportedInputDTO> interactionInputs) {
        step.addProperty(
                new SupportedInputsProperty(
                        INTERACTION_INPUTS,
                        interactionInputs.stream()
                                .map(SupportedInputDTO::getBusinessObject)
                                .toList()
                )
        );
    }
}
