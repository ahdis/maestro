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

package net.ihe.gazelle.maestro.validation.step.technical.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.technical.dto.test.StepDTO;
import net.ihe.gazelle.maestro.validation.step.business.ValidationStepDefinition;

@JsonTypeName(ValidationStepDefinition.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ValidationStepDTO extends StepDTO {

    public ValidationStepDTO() {
        super(new Step());
    }

    public ValidationStepDTO(Step step) {
        super(step);
    }

    @JsonProperty(ValidationStepDefinition.VALIDATION_SERVICE)
    public String getValidationService() {
        return step.getPropertyValue(ValidationStepDefinition.VALIDATION_SERVICE);
    }

    public void setValidationService(String validationService) {
        step.addProperty(
                new StringProperty(ValidationStepDefinition.VALIDATION_SERVICE, validationService)
        );
    }

    @JsonProperty(ValidationStepDefinition.VALIDATION_PROFILE)
    public String getValidationProfile() {
        return step.getPropertyValue(ValidationStepDefinition.VALIDATION_PROFILE);
    }

    public void setValidationProfile(String validationProfile) {
        step.addProperty(
                new StringProperty(ValidationStepDefinition.VALIDATION_PROFILE, validationProfile)
        );
    }

    @JsonProperty(ValidationStepDefinition.CONTENT_TO_VALIDATE)
    public String getContentToValidate() {
        return step.getPropertyValue(ValidationStepDefinition.CONTENT_TO_VALIDATE);
    }

    public void setContentToValidate(String contentToValidate) {
        step.addProperty(
                new StringProperty(ValidationStepDefinition.CONTENT_TO_VALIDATE, contentToValidate)
        );
    }
}
