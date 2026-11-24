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

package net.ihe.gazelle.maestro.interpreter.business.steps;

import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.interpreter.business.MaestroSession;

import java.util.Objects;

public class Validate extends Step {

    public static final String TYPE = "VALIDATION";

    private String validationService;
    private String validationProfile;
    private String contentToValidate;

    @Override
    public StepRunReport execute(MaestroSession session) {
        session.onStepRunStarted(name + " " + TYPE);
        StepResult result = StepResult.FAILED;
        if (contentToValidate != null) {
            Object actualContent = resolveReference(session, contentToValidate);
            if (!"ERROR".equals(actualContent)) {
                result = StepResult.PASSED;
            }
        }
        if (outputMappings != null) {
            String mapping = outputMappings.get(name);
            if (mapping != null) {
                session.setVariable(mapping, result);
            }
        }
        session.onStepRunFinished(name + " " + TYPE + " " + result);
        return new StepRunReport()
                .setStepName(name)
                .setType(TYPE)
                .setResult(result);
    }

    public String getValidationService() {
        return validationService;
    }

    public Validate setValidationService(String validationService) {
        this.validationService = validationService;
        return this;
    }

    public String getValidationProfile() {
        return validationProfile;
    }

    public Validate setValidationProfile(String validationProfile) {
        this.validationProfile = validationProfile;
        return this;
    }

    public String getContentToValidate() {
        return contentToValidate;
    }

    public Validate setContentToValidate(String contentToValidate) {
        this.contentToValidate = contentToValidate;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Validate validate)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(validationService, validate.validationService)
                && Objects.equals(validationProfile, validate.validationProfile)
                && Objects.equals(contentToValidate, validate.contentToValidate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), validationService, validationProfile, contentToValidate);
    }
}
