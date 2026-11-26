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
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.technical.dto.property.PropertyDTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;

import java.util.List;

@JsonTypeName(ValidationStepDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ValidationStepDTO extends StepDTO {

    public static final String TYPE = "VALIDATION";

    public ValidationStepDTO() {
        super(new Step().setType(TYPE));
    }

    public ValidationStepDTO(Step step) {
        super(step);
    }

    @JsonProperty("validationService")
    public String getValidationService() {
        return step.getPropertyValue("validationService");
    }

    public void setValidationService(String validationService) {
        step.addProperty(
                new StringProperty("validationService", validationService)
        );
    }

    @JsonProperty("validationProfile")
    public String getValidationProfile() {
        return step.getPropertyValue("validationProfile");
    }

    public void setValidationProfile(String validationProfile) {
        step.addProperty(
                new StringProperty("validationProfile", validationProfile)
        );
    }

    @JsonProperty("contentToValidate")
    public String getContentToValidate() {
        return step.getPropertyValue("contentToValidate");
    }

    public void setContentToValidate(String contentToValidate) {
        step.addProperty(
                new StringProperty("contentToValidate", contentToValidate)
        );
    }

    @Override
    public List<PropertyDTO> getProperties() {
        return step.getProperties().stream()
                .map(SubTypingDTO::fromBusinessObject)
                .map(PropertyDTO.class::cast)
                .toList();
    }
}
