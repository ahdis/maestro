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

import com.fasterxml.jackson.annotation.JsonProperty;
import net.ihe.gazelle.maestro.api.technical.dto.property.PropertyDTO;
import net.ihe.gazelle.maestro.interpreter.business.steps.Step;
import net.ihe.gazelle.maestro.interpreter.technical.InstructionDTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public abstract class AbstractStepDTO<T extends Step> extends InstructionDTO<T> {

    protected AbstractStepDTO(T instruction) {
        super(instruction);
    }

    @JsonProperty("name")
    public String getName() {
        return instruction.getName();
    }

    public void setName(String name) {
        instruction.setName(name);
    }

    @JsonProperty("description")
    public String getDescription() {
        return instruction.getDescription();
    }

    public void setDescription(String description) {
        instruction.setDescription(description);
    }

    @JsonProperty("acceptUnsolicitedEvidence")
    public Boolean getAcceptUnsolicitedEvidence() {
        return instruction.getAcceptUnsolicitedEvidence();
    }

    public void setAcceptUnsolicitedEvidence(Boolean acceptUnsolicitedEvidence) {
        instruction.setAcceptUnsolicitedEvidence(
                Objects.requireNonNullElse(acceptUnsolicitedEvidence, false)
        );
    }

    @SuppressWarnings("rawtypes")
    @JsonProperty("additionalProperties")
    public List<PropertyDTO> getAdditionalProperties() {
        return instruction.getAdditionalProperties().stream()
                .map(SubTypingDTO::fromBusinessObject)
                .map(PropertyDTO.class::cast)
                .toList();
    }

    @SuppressWarnings("rawtypes")
    public void setAdditionalProperties(List<PropertyDTO> additionalProperties) {
        instruction.setAdditionalProperties(
                additionalProperties.stream()
                        .map(PropertyDTO::getBusinessObject)
                        .toList()
        );
    }

    @JsonProperty("outputMappings")
    public Map<String, String> getOutputMappings() {
        return instruction.getOutputMappings();
    }

    @JsonProperty("outputMappings")
    public void setOutputMappings(Map<String, String> outputMappings) {
        instruction.setOutputMappings(outputMappings);
    }
}
