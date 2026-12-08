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

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import net.ihe.gazelle.framework.modelvalidator.business.RuleResult;
import net.ihe.gazelle.maestro.api.technical.dto.test.TestDTO;
import net.ihe.gazelle.oidc.rest.business.ProtectedResource;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.ExampleObject;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import static net.ihe.gazelle.maestro.quarkus.ws.Constants.TEST_CASE_JSON;
import static net.ihe.gazelle.maestro.quarkus.ws.Constants.TEST_CASE_YAML;

/**
 * Controller for validating test models.
 */
@Path("/v1")
public interface TestModelValidationController {

    /**
     * Name of the interface.
     */
    String INTERFACE_NAME = "Test Model Validation API";

    /**
     * Validates the supplied test case definition to ensure it is well formatted and can be safely executed.
     *
     * @param contentType the media type of the submitted test case, such as JSON or YAML
     * @param testString the serialized test case definition to validate
     * @return a response containing the validation results when successful, or an error response when validation cannot be completed
     */
    @POST
    @ProtectedResource
    @Consumes({MediaType.APPLICATION_JSON, "application/yaml"})
    @Produces(MediaType.APPLICATION_JSON)
    @Tag(name = INTERFACE_NAME)
    @SecurityRequirement(name = "Keycloak")
    @Operation(
            summary = "Validate a test case.",
            description = """
                       This API is used to validate a test case to prevent the execution of an invalid test case.
                    """
    )
    @APIResponse(
            responseCode = "200",
            description = "Test case is well formatted.",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = RuleResult[].class)
            )
    )
    @APIResponse(
            responseCode = "401",
            description = "Unauthorized to validate a test case"
    )
    @APIResponse(
            responseCode = "500",
            description = "Unexpected Error"
    )
    Response validate(
            @HeaderParam(HttpHeaders.CONTENT_TYPE) String contentType,
            @RequestBody(
                    description = "The test case to validate.",
                    content = {@Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = TestDTO.class),
                            examples = {
                                    @ExampleObject(name = "Simple example", value = TEST_CASE_JSON),
                            }
                    ), @Content(
                            mediaType = "application/yaml",
                            schema = @Schema(implementation = TestDTO.class),
                            examples = {
                                    @ExampleObject(name = "Simple example", value = TEST_CASE_YAML),
                            }
                    )}
            ) String testString
    );
}
