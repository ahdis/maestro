/*
 * Copyright 2025-2026 IHE International.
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

import com.fasterxml.jackson.annotation.*;
import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.technical.dto.property.PropertyDTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.DTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.AbstractMap;
import java.util.List;
import java.util.Map;

@Schema(
        name = "Step",
        description = "An abstract test step to execute."
)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
        "name",
        "timeout",
        "properties",
        "acceptUnsolicitedEvidence",
        "isSkippable",
        "outputMappings",
})
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
public abstract class StepDTO implements SubTypingDTO<Step> {

    @JsonIgnore
    public static final String MAPPING_DELIMITER = ":";

    @JsonIgnore
    protected Step step;

    protected StepDTO(Step step) {
        this.step = step;
    }

    @Schema(
            name = "name",
            description = "The name of the test step",
            required = true
    )
    @JsonProperty("name")
    public String getName() {
        return step.getName();
    }

    public void setName(String name) {
        step.setName(name);
    }

    @Schema(
            name = "timeout",
            type = SchemaType.NUMBER,
            description = "The maximum time in milliseconds to let the execution running.",
            examples = "60000"
    )
    @JsonProperty("timeout")
    public Long getTimeout() {
        return step.getTimeout();
    }

    public void setTimeout(Long timeout) {
        step.setTimeout(timeout);
    }

    @Schema(
            name = "properties",
            description = "A list of additional properties used by the step during execution."
    )
    @JsonProperty("properties")
    @SuppressWarnings({"java:S3740", "rawtypes"})
    public List<PropertyDTO> getProperties() {
        return step.getProperties().stream()
                .filter(property -> !additionalPropertiesToIgnore().contains(property.getName()))
                .map(SubTypingDTO::fromBusinessObject)
                .map(PropertyDTO.class::cast)
                .toList();
    }

    @SuppressWarnings({"java:S3740", "rawtypes"})
    public void setProperties(List<PropertyDTO> propertyDTOs) {
        if (propertyDTOs != null) {
            propertyDTOs.stream()
                .filter(propertyDTO -> !additionalPropertiesToIgnore().contains(propertyDTO.getName()))
                .map(DTO::getBusinessObject)
                .map(Property.class::cast)
                .forEach(step::addProperty);
        }
    }

    @Schema(
            name = "acceptUnsolicitedEvidence",
            description = "Whether the step accepts unsolicited evidence."
    )
    @JsonProperty("acceptUnsolicitedEvidence")
    public boolean getAcceptUnsolicitedEvidence() {
        return step.isAcceptUnsolicitedEvidence();
    }

    public void setAcceptUnsolicitedEvidence(boolean acceptUnsolicitedEvidence) {
        step.setAcceptUnsolicitedEvidence(acceptUnsolicitedEvidence);
    }

    @Schema(
            name = "isSkippable",
            description = "Whether the step can be skipped during execution."
    )
    @JsonProperty("isSkippable")
    public boolean isSkippable() {
        return step.isSkippable();
    }

    public void setSkippable(boolean skippable) {
        step.setSkippable(skippable);
    }

    @Schema(
            name = "outputMappings",
            description = "A list of mapping for the outputs of the test step."
    )
    @JsonProperty("outputMappings")
    public List<String> getOutputMappings() {
        return step.getOutputMappings().entrySet().stream()
                .map(StepDTO::formatMapping)
                .toList();
    }

    public void setOutputMappings(List<String> mappings) {
        if (mappings != null) {
            mappings.stream()
                    .map(StepDTO::parseMapping)
                    .forEach(e -> step.addOutputMapping(e.getKey(), e.getValue()));
        }
    }

    public abstract List<String> additionalPropertiesToIgnore();

    @Override
    public boolean isEligibleDTO(Step object) {
        return step.getType().equals(object.getType());
    }

    @Override
    @JsonIgnore
    public Step getBusinessObject() {
        return step;
    }

    @Override
    public SubTypingDTO<Step> initWithBusinessObject(Step step) {
        this.step = step;
        return this;
    }

    @Override
    public Class<Step> getBusinessObjectClass() {
        return Step.class;
    }

    private static Map.Entry<String, String> parseMapping(String outputMapping) {
        String[] mapping = outputMapping.split(MAPPING_DELIMITER);
        if (mapping.length == 2) {
            return new AbstractMap.SimpleEntry<>(mapping[0], mapping[1]);
        } else {
            throw new IllegalArgumentException("Invalid output mapping: " + outputMapping);
        }
    }

    private static String formatMapping(Map.Entry<String, String> outputMapping) {
        return outputMapping.getKey() + MAPPING_DELIMITER + outputMapping.getValue();
    }
}

