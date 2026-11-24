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
import net.ihe.gazelle.maestro.interpreter.business.steps.Validate;

@JsonTypeName(Validate.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ValidateDTO extends AbstractStepDTO<Validate> {

    public ValidateDTO() {
        super(new Validate());
    }

    public ValidateDTO(Validate validate) {
        super(validate);
    }

    @JsonProperty("validationService")
    public String getValidationService() {
        return instruction.getValidationService();
    }

    public void setValidationService(String validationService) {
        instruction.setValidationService(validationService);
    }

    @JsonProperty("validationProfile")
    public String getValidationProfile() {
        return instruction.getValidationProfile();
    }

    public void setValidationProfile(String validationProfile) {
        instruction.setValidationProfile(validationProfile);
    }

    @JsonProperty("contentToValidate")
    public String getContentToValidate() {
        return instruction.getContentToValidate();
    }

    public void setContentToValidate(String contentToValidate) {
        instruction.setContentToValidate(contentToValidate);
    }

    @Override
    public Class<Validate> getBusinessObjectClass() {
        return Validate.class;
    }
}
