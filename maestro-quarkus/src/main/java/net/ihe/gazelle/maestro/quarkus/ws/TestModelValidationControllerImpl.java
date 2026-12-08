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

package net.ihe.gazelle.maestro.quarkus.ws;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.ihe.gazelle.framework.modelvalidator.business.ObjectResult;
import net.ihe.gazelle.framework.modelvalidator.business.RuleResult;
import net.ihe.gazelle.maestro.api.business.test.Test;
import net.ihe.gazelle.maestro.api.business.test.TestValidator;
import net.ihe.gazelle.maestro.api.technical.dto.test.TestDTO;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonYamlSerDes;
import net.ihe.gazelle.modelmarshaller.technical.serialization.TextSerDes;

import java.util.List;

/**
 * Controller for validating test models.
 */
public class TestModelValidationControllerImpl implements TestModelValidationController {

    /**
     * Default constructor.
     */
    public TestModelValidationControllerImpl() {
        // Default constructor
    }

    @Override
    public Response validate(String contentType, String testString) {
        TextSerDes serDes;
        if (MediaType.APPLICATION_JSON.equals(contentType)) {
            serDes = new JacksonSerDes();
        } else {
            serDes = new JacksonYamlSerDes();
        }
        Test test = serDes.deserialize(testString, TestDTO.class).getBusinessObject();

        TestValidator validator = new TestValidator();
        ObjectResult result = validator.validate(test);
        List<RuleResult> report = result.getAllInvalidRules();
        return Response.ok(report.toString()).build();
    }
}
