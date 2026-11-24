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

package net.ihe.gazelle.maestro.interpreter.technical.step;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.technical.dto.test.SupportedInputDTO;
import net.ihe.gazelle.maestro.interpreter.business.steps.UserInteraction;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;

import java.util.List;

@JsonTypeName(UserInteraction.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class UserInteractionDTO extends AbstractStepDTO<UserInteraction> {

    public UserInteractionDTO() {
        super(new UserInteraction());
    }

    public UserInteractionDTO(UserInteraction userInteraction) {
        super(userInteraction);
    }

    @JsonProperty("interactionTitle")
    public String getInteractionTitle() {
        return instruction.getInteractionTitle();
    }

    @JsonProperty("interactionTitle")
    public void setInteractionTitle(String interactionTitle) {
        instruction.setInteractionTitle(interactionTitle);
    }

    @JsonProperty("message")
    public String getMessage() {
        return instruction.getMessage();
    }

    @JsonProperty("message")
    public void setMessage(String message) {
        instruction.setMessage(message);
    }

    @SuppressWarnings("rawtypes")
    @JsonProperty("interactionInputs")
    public List<SupportedInputDTO> getInteractionInputs() {
        return instruction.getInteractionInputs().stream()
                .map(SubTypingDTO::fromBusinessObject)
                .map(SupportedInputDTO.class::cast)
                .toList();
    }

    @SuppressWarnings("rawtypes")
    @JsonProperty("interactionInputs")
    public void setInteractionInputs(List<SupportedInputDTO> interactionInputs) {
        instruction.setInteractionInputs(
                interactionInputs.stream()
                        .map(SupportedInputDTO::getBusinessObject)
                        .toList()
        );
    }

    @Override
    public Class<UserInteraction> getBusinessObjectClass() {
        return UserInteraction.class;
    }
}
