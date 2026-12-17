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

import com.fasterxml.jackson.databind.DeserializationFeature;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.ihe.gazelle.maestro.api.business.test.Test;
import net.ihe.gazelle.maestro.api.business.test.TestValidator;
import net.ihe.gazelle.maestro.api.technical.dto.test.TestDTO;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonYamlSerDes;
import net.ihe.gazelle.modelmarshaller.technical.jackson.ObjectMapperBuilder;
import net.ihe.gazelle.modelmarshaller.technical.jackson.YamlMapperBuilder;
import net.ihe.gazelle.modelmarshaller.technical.serialization.DeserializationException;
import net.ihe.gazelle.modelmarshaller.technical.serialization.TextSerDes;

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
        try {
            TextSerDes serDes;
            if (MediaType.APPLICATION_JSON.equals(contentType)) {
                serDes = new JacksonSerDes(new ObjectMapperBuilder()
                        .getBuilder()
                        .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                        .build());
            } else {
                serDes = new JacksonYamlSerDes(new YamlMapperBuilder()
                        .getBuilder()
                        .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                        .build());
            }
            Test test = serDes.deserialize(testString, TestDTO.class).getBusinessObject();

            return Response.ok(
                    new TestValidator()
                            .validate(test)
                            .getAllInvalidRules()
                            .toString()
            ).build();
        } catch (DeserializationException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getCause().getMessage()).build();
        }
    }
}
