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

import net.ihe.gazelle.maestro.api.business.property.IntegerProperty;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.technical.dto.property.IntegerPropertyDTO;
import net.ihe.gazelle.maestro.api.technical.dto.property.PropertyDTO;
import net.ihe.gazelle.maestro.api.technical.dto.property.StringPropertyDTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import net.ihe.gazelle.modelmarshaller.technical.serialization.TextSerDes;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StepDTOTest {

    private static final TextSerDes SER_DES = new JacksonSerDes();
    private static final Path STEP_JSON = Path.of("src/test/resources/test/step.json");

    @SuppressWarnings("rawtypes")
    @Test
    void shouldExposeBusinessProperties() {
        Step step = new Step()
                .setName("test-step")
                .setType("VALIDATION")
                .setProperties(List.of(
                        new StringProperty("validationService", "testService"),
                        new StringProperty("validationProfile", "testProfile"),
                        new StringProperty("contentToValidate", "content"),
                        new StringProperty("xpath", "//root/element"),
                        new IntegerProperty("timeout", 30)
                ));
        step.addOutputMapping("result", "extractedValue");

        StepDTO dto = (StepDTO) SubTypingDTO.fromBusinessObject(step);

        assertEquals("test-step", dto.getName());
        assertInstanceOf(ValidationStepDTO.class, SubTypingDTO.fromBusinessObject(step));

        List<PropertyDTO> properties = dto.getProperties();
        assertEquals(2, properties.size());

        StringPropertyDTO stringPropertyDTO = properties.stream()
                .filter(StringPropertyDTO.class::isInstance)
                .map(StringPropertyDTO.class::cast)
                .findFirst()
                .orElseThrow();
        assertEquals("xpath", stringPropertyDTO.getName());
        assertEquals("//root/element", stringPropertyDTO.getValue());

        IntegerPropertyDTO integerPropertyDTO = properties.stream()
                .filter(IntegerPropertyDTO.class::isInstance)
                .map(IntegerPropertyDTO.class::cast)
                .findFirst()
                .orElseThrow();
        assertEquals("timeout", integerPropertyDTO.getName());
        assertEquals(30, integerPropertyDTO.getValue());

        List<String> outputMappings = dto.getOutputMappings();
        assertEquals(1, outputMappings.size());
        assertEquals("result:extractedValue", outputMappings.getFirst());
    }

    @Test
    void shouldUpdateBusinessObjectFromPropertyDtos() {
        AssertEqualsStepDTO dto = new AssertEqualsStepDTO();
        dto.setName("assert-step");
        dto.setExpected("value");
        dto.setActual("value");

        dto.setOutputMappings(List.of("encoded:outputValue", "size:outputSize"));

        Step businessObject = dto.getBusinessObject();
        assertEquals("assert-step", businessObject.getName());
        assertEquals(AssertEqualsStepDTO.TYPE, businessObject.getType());
        assertEquals(2, businessObject.getProperties().size());

        assertTrue(businessObject.getProperties().stream().anyMatch(property ->
                "expected".equals(property.getName()) && "value".equals(property.getValue())));
        assertTrue(businessObject.getProperties().stream().anyMatch(property ->
                "actual".equals(property.getName()) && "value".equals(property.getValue())));

        Map<String, String> outputMappings = businessObject.getOutputMappings();
        assertEquals(2, outputMappings.size());
        assertEquals("outputValue", outputMappings.get("encoded"));
        assertEquals("outputSize", outputMappings.get("size"));
    }

    @Test
    void shouldHandleNullProperties() {
        AssertEqualsStepDTO dto = new AssertEqualsStepDTO();
        dto.setName("minimal-step");
        dto.setProperties(null);

        Step businessObject = dto.getBusinessObject();
        assertNotNull(businessObject.getProperties());
        assertTrue(businessObject.getProperties().isEmpty());
    }

    @Test
    void shouldHandleNullOutputMappings() {
        AssertEqualsStepDTO dto = new AssertEqualsStepDTO();
        dto.setName("no-mapping-step");
        dto.setAcceptUnsolicitedEvidence(false);
        dto.setSkippable(false);
        dto.setOutputMappings(null);

        Step businessObject = dto.getBusinessObject();
        assertNotNull(businessObject.getOutputMappings());
        assertTrue(businessObject.getOutputMappings().isEmpty());
    }

    @Test
    void shouldHandleEmptyOutputMappings() {
        AssertEqualsStepDTO dto = new AssertEqualsStepDTO();
        dto.setName("empty-mapping-step");
        dto.setOutputMappings(List.of());

        Step businessObject = dto.getBusinessObject();
        assertNotNull(businessObject.getOutputMappings());
        assertTrue(businessObject.getOutputMappings().isEmpty());
    }

    @Test
    void shouldThrowExceptionForInvalidOutputMapping() {
        AssertEqualsStepDTO dto = new AssertEqualsStepDTO();
        List<String> invalidMapping = List.of("invalidMapping");
        List<String> tooManyDelimiters = List.of("key:value:extra");

        // Missing delimiter
        assertThrows(IllegalArgumentException.class, () ->
                dto.setOutputMappings(invalidMapping));

        // Too many delimiters
        assertThrows(IllegalArgumentException.class, () ->
                dto.setOutputMappings(tooManyDelimiters));
    }

    @Test
    void shouldHandleMultipleOutputMappings() {
        AssertEqualsStepDTO dto = new AssertEqualsStepDTO();
        dto.setName("multi-mapping-step");
        dto.setOutputMappings(List.of(
                "output1:variable1",
                "output2:variable2",
                "output3:variable3"
        ));

        Step businessObject = dto.getBusinessObject();
        Map<String, String> mappings = businessObject.getOutputMappings();

        assertEquals(3, mappings.size());
        assertEquals("variable1", mappings.get("output1"));
        assertEquals("variable2", mappings.get("output2"));
        assertEquals("variable3", mappings.get("output3"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldSerializeToJson() {
        Step source = new Step()
                .setName("serialize-step")
                .setType(AssertEqualsStepDTO.TYPE)
                .setAcceptUnsolicitedEvidence(true)
                .setSkippable(false)
                .setProperties(List.of(
                        new StringProperty("expected", "response.status == 200")
                                .setDateTime(Instant.now())
                                .setUserId("user"),
                        new StringProperty("actual", "response.status == 200"),
                        new StringProperty("additionalProperty", "test")
                ));
        source.addOutputMapping("assertionResult", "testResult");

        String json = assertDoesNotThrow(() -> SER_DES.serializeAsString(new AssertEqualsStepDTO(source)));
        Map<String, Object> payload = assertDoesNotThrow(() -> SER_DES.deserialize(json, Map.class));
        Map<String, Object> assertEqual = (Map<String, Object>) payload.get(AssertEqualsStepDTO.TYPE);

        String expected = (String) assertEqual.get("expected");
        assertEquals("response.status == 200", expected);

        String actual = (String) assertEqual.get("actual");
        assertEquals("response.status == 200", actual);

        assertEquals("serialize-step", assertEqual.get("name"));

        List<Map<String, Object>> properties = (List<Map<String, Object>>) assertEqual.get("properties");
        assertEquals(1, properties.size());

        List<String> outputMappings = (List<String>) assertEqual.get("outputMappings");
        assertEquals(1, outputMappings.size());
        assertEquals("assertionResult:testResult", outputMappings.getFirst());
    }

    @Test
    void shouldDeserializeFromFixtureJson() {
        String json = assertDoesNotThrow(() -> Files.readString(STEP_JSON));
        ValidationStepDTO dto = assertDoesNotThrow(() -> SER_DES.deserialize(json, ValidationStepDTO.class));

        Step restored = dto.getBusinessObject();
        assertEquals("validate-response", restored.getName());
        assertEquals(ValidationStepDTO.TYPE, restored.getType());
        assertEquals(4, restored.getProperties().size());

        assertTrue(restored.getProperties().stream().anyMatch(property ->
                "expectedStatus".equals(property.getName()) && (Integer) property.getValue() == 200));
        assertTrue(restored.getProperties().stream().anyMatch(property ->
                "endpoint".equals(property.getName()) && "https://test.example.com/api".equals(property.getValue())));

        Map<String, String> mappings = restored.getOutputMappings();
        assertEquals(2, mappings.size());
        assertEquals("actualResponse", mappings.get("responseBody"));
        assertEquals("actualStatus", mappings.get("statusCode"));
    }

    @Test
    void shouldCreateEmptyStep() {
        AssertEqualsStepDTO dto = new AssertEqualsStepDTO();

        Step businessObject = dto.getBusinessObject();
        assertNotNull(businessObject);
        assertNull(businessObject.getName());
        assertNotNull(businessObject.getType());
        assertNotNull(businessObject.getProperties());
        assertTrue(businessObject.getProperties().isEmpty());
        assertNotNull(businessObject.getOutputMappings());
        assertTrue(businessObject.getOutputMappings().isEmpty());
    }

    @Test
    void shouldCreateStepWithBusinessObject() {
        Step step = new Step()
                .setName("existing-step")
                .setType(AssertEqualsStepDTO.TYPE);

        AssertEqualsStepDTO dto = new AssertEqualsStepDTO(step);

        assertEquals("existing-step", dto.getName());
        assertSame(step, dto.getBusinessObject());
    }

    @Test
    void shouldRoundTripSerializationDeserialization() {
        Step original = new Step()
                .setName("roundtrip-step")
                .setType(AssertEqualsStepDTO.TYPE)
                .setProperties(List.of(
                        new StringProperty("expected", "value1"),
                        new StringProperty("actual", "test")
                ));
        original.addOutputMapping("out1", "var1");
        original.addOutputMapping("out2", "var2");

        AssertEqualsStepDTO originalDto = new AssertEqualsStepDTO(original);
        String json = assertDoesNotThrow(() -> SER_DES.serializeAsString(originalDto));
        StepDTO deserializedDto = assertDoesNotThrow(() -> SER_DES.deserialize(json, StepDTO.class));

        Step restored = deserializedDto.getBusinessObject();
        assertEquals(original.getName(), restored.getName());
        assertEquals(original.getType(), restored.getType());
        assertEquals(original.getProperties().size(), restored.getProperties().size());
        assertEquals(original.getOutputMappings().size(), restored.getOutputMappings().size());

        original.getProperties().forEach(prop ->
            assertTrue(restored.getProperties().stream()
                    .anyMatch(p -> p.getName().equals(prop.getName()) && p.getValue().equals(prop.getValue()))));

        original.getOutputMappings().forEach((key, value) ->
            assertEquals(value, restored.getOutputMappings().get(key)));
    }
}
