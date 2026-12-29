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
        name = "ValidationStep",
        description = "A Validation Step is an automated step used to validate some content with validation service."
)
@JsonTypeName(ValidationStepDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ValidationStepDTO extends StepDTO {

    public static final String TYPE = "VALIDATION";
    public static final String VALIDATION_SERVICE = "validationService";
    public static final String VALIDATION_PROFILE = "validationProfile";
    public static final String CONTENT_TO_VALIDATE = "contentToValidate";

    public ValidationStepDTO() {
        super(new Step().setType(TYPE));
    }

    @JsonCreator
    public ValidationStepDTO(
            @JsonProperty(value = VALIDATION_SERVICE, required = true)
            String validationService,
            @JsonProperty(value = VALIDATION_PROFILE, required = true)
            String validationProfile,
            @JsonProperty(CONTENT_TO_VALIDATE)
            String contentToValidate
    ) {
        this();
        setValidationService(validationService);
        setValidationProfile(validationProfile);
        if (contentToValidate != null) {
            setContentToValidate(contentToValidate);
        }
    }

    public ValidationStepDTO(Step step) {
        super(step);
    }

    @Override
    public List<String> additionalPropertiesToIgnore() {
        return List.of(
                VALIDATION_SERVICE,
                VALIDATION_PROFILE,
                CONTENT_TO_VALIDATE
        );
    }

    @Schema(
            name = VALIDATION_SERVICE,
            description = "The name of the validation service that will be called to validate the content."
    )
    @JsonProperty(VALIDATION_SERVICE)
    public String getValidationService() {
        return step.getPropertyValue(VALIDATION_SERVICE);
    }

    public void setValidationService(String validationService) {
        step.addProperty(new StringProperty(VALIDATION_SERVICE, validationService));
    }

    @Schema(
            name = VALIDATION_PROFILE,
            description = "The name of the validation profile that will be used to validate the content."
    )
    @JsonProperty(VALIDATION_PROFILE)
    public String getValidationProfile() {
        return step.getPropertyValue(VALIDATION_PROFILE);
    }

    public void setValidationProfile(String validationProfile) {
        step.addProperty(new StringProperty(VALIDATION_PROFILE, validationProfile));
    }

    @Schema(
            name = CONTENT_TO_VALIDATE,
            description = "The content to validate."
    )
    @JsonProperty(CONTENT_TO_VALIDATE)
    public String getContentToValidate() {
        return step.getOptionalPropertyValue(CONTENT_TO_VALIDATE);
    }

    public void setContentToValidate(String contentToValidate) {
        step.addProperty(new StringProperty(CONTENT_TO_VALIDATE, contentToValidate));
    }
}
