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

package net.ihe.gazelle.maestro.quarkus;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.restassured.config.EncoderConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import jakarta.ws.rs.core.MediaType;
import net.ihe.gazelle.security.mocks.KeycloakMockResource;
import org.apache.http.HttpHeaders;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.config;
import static io.restassured.RestAssured.given;
import static net.ihe.gazelle.security.mocks.OIDCJWTGenerator.getValidJwt;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

@QuarkusTest
@TestProfile(TestRunControllerProfile.class)
@QuarkusTestResource(KeycloakMockResource.class)
class TestModelValidationTest {

    private static String jwt;

    @BeforeAll
    static void setUp() {
        jwt = getValidJwt();
    }

    @Test
    void shouldReturnEmptyValidationReportForValidTest() {
        String test = """
                {
                  "id": "valid-test",
                  "name": "Valid test",
                  "gradingMethod": "MONITORED",
                  "steps": [
                    {
                      "UNIT_TEST": {
                        "name": "step1",
                        "requiredInput": "${myInput}"
                      }
                    },
                    {
                      "GRADING": {
                        "name": "grade"
                      }
                    }
                  ],
                  "supportedInputs": [{
                    "id": "myInput",
                    "type": "TEXT",
                    "label": "My Input"
                  }]
                }
                """;
        assertValidationContains(test, "[]", MediaType.APPLICATION_JSON);
    }

    @Test
    void shouldReturnEmptyValidationReportForValidYamlTest() {
        String test = """
                id: valid-test
                name: Valid test
                gradingMethod: MONITORED
                steps:
                  - UNIT_TEST:
                      name: step1
                      requiredInput: ${myInput}
                  - GRADING:
                      name: grade
                supportedInputs:
                  - id: myInput
                    type: TEXT
                    label: My Input
                """;
        assertValidationContains(test, "[]", "application/yaml");
    }

    @Test
    void shouldFailValidationWithoutNameTest() {
        String test = """
                {
                  "id": "invalid-test",
                  "steps": [
                    {
                      "UNIT_TEST": {
                        "name": "step1",
                        "requiredInput": "required"
                      }
                    }
                  ]
                }
                """;

        assertValidationContains(test,
                "Name must be set and not empty",
                MediaType.APPLICATION_JSON);
    }

    @Test
    void shouldFailYamlValidationWithoutNameTest() {
        String test = """
                id: invalid-test
                steps:
                  - UNIT_TEST:
                      name: step1
                      requiredInput: required
                """;

        assertValidationContains(test, "Name must be set and not empty", "application/yaml");
    }

    @Test
    void shouldRejectAutomatedTestWithGradingStep() {
        String test = """
                {
                  "id": "automated-with-grading",
                  "name": "Automated test",
                  "gradingMethod": "AUTOMATED",
                  "steps": [{"GRADING": {"name": "grade"}}]
                }
                """;

        assertValidationContains(test, "Automated tests must not have a grading step", MediaType.APPLICATION_JSON);
    }

    @Test
    void shouldRejectYamlAutomatedTestWithGradingStep() {
        String test = """
                id: automated-with-grading
                name: Automated test
                gradingMethod: AUTOMATED
                steps:
                  - GRADING:
                      name: grade
                """;

        assertValidationContains(test, "Automated tests must not have a grading step", "application/yaml");
    }

    @Test
    void shouldRejectMonitoredTestWithoutFinalGradingStep() {
        String test = """
                {
                  "id": "monitored-without-grading",
                  "name": "Monitored test",
                  "gradingMethod": "MONITORED",
                  "steps": [
                    {
                      "UNIT_TEST": {
                        "name": "run",
                        "requiredInput": "required"
                      }
                    }
                  ]
                }
                """;

        assertValidationContains(test, "Monitored and self assessed tests must have a grading step as their last step", MediaType.APPLICATION_JSON);
    }

    @Test
    void shouldRejectYamlMonitoredTestWithoutFinalGradingStep() {
        String test = """
                id: monitored-without-grading
                name: Monitored test
                gradingMethod: MONITORED
                steps:
                  - UNIT_TEST:
                      name: run
                      requiredInput: required
                """;

        assertValidationContains(test, "Monitored and self assessed tests must have a grading step as their last step",
                "application/yaml");
    }

    @Test
    void shouldRejectReferenceToMissingSupportedInput() {
        String test = """
                {
                  "id": "missing-input-reference",
                  "name": "Test with missing input",
                  "gradingMethod": "AUTOMATED",
                  "steps": [
                    {
                      "UNIT_TEST": {
                        "name": "run",
                        "requiredInput": "${missingInput}"
                      }
                    }
                  ],
                  "supportedInputs": [{
                    "id": "myInput",
                    "type": "TEXT",
                    "label": "My Input"
                  }]
                }
                """;

        assertValidationContains(test,
                "Every reference property in the configured steps must point to an existing supported input",
                MediaType.APPLICATION_JSON);
    }

    @Test
    void shouldRejectYamlReferenceToMissingSupportedInput() {
        String test = """
                id: missing-input-reference
                name: Test with missing input
                gradingMethod: AUTOMATED
                steps:
                  - UNIT_TEST:
                      name: run
                      requiredInput: ${missingInput}
                supportedInputs:
                  - id: myInput
                    type: TEXT
                    label: My Input
                """;

        assertValidationContains(test,
                "Every reference property in the configured steps must point to an existing supported input",
                "application/yaml");
    }

    private static void assertValidationContains(String test, String expectedError, String contentType) {
        RequestSpecification request = given()
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                .body(test);

        if ("application/yaml".equals(contentType)) {
            request.config(config().encoderConfig(
                    EncoderConfig.encoderConfig().encodeContentTypeAs(contentType, ContentType.TEXT)));
        }

        String report = request.when().post("/v1/test/validate")
                .then()
                //.statusCode(200)
                .contentType(MediaType.APPLICATION_JSON)
                .extract().asString();

         assertThat(report, containsString(expectedError));
    }
}
