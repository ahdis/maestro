package net.ihe.gazelle.maestro.quarkus.ws;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.Path;
import net.ihe.gazelle.maestro.quarkus.dto.RegisterCustomModuleCustomizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StepDefinitionResourceTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void configureMapper() {
        new RegisterCustomModuleCustomizer().customize(mapper);
    }

    @Test
    void versionOnePublishesOnlyExecutionMetadata() throws Exception {
        assertEquals("/v1/step-definitions", StepDefinitionResource.class.getAnnotation(Path.class).value());
        JsonNode catalog = mapper.valueToTree(new StepDefinitionResource().definitions());
        assertEquals(Set.of("version", "steps"), catalog.properties().stream()
                .map(Map.Entry::getKey).collect(Collectors.toSet()));
        assertEquals(1, catalog.required("version").intValue());
        JsonNode steps = catalog.required("steps");
        assertTrue(steps.isArray() && !steps.isEmpty());
        for (JsonNode step : steps) {
            assertEquals(5, step.size());
            assertTrue(step.required("type").isTextual());
            assertTrue(step.required("inputs").isArray());
            assertTrue(step.required("outputs").isObject());
            assertTrue(step.required("additionalInputs").isBoolean());
            assertTrue(step.required("timeout").isBoolean());
            for (JsonNode field : step.get("inputs")) {
                assertEquals(field.has("defaultValue") ? 6 : 5, field.size());
                assertTrue(field.required("name").isTextual());
                assertTrue(field.required("label").isTextual());
                assertTrue(field.required("type").isTextual());
                assertTrue(field.required("required").isBoolean());
                assertTrue(field.required("choices").isArray());
                if (field.has("defaultValue")) assertTrue(field.get("defaultValue").isTextual());
            }
        }
        JsonNode simulation = stepByType(steps, "SIMULATION");
        assertEquals(mapper.readTree("""
                {"type":"SIMULATION","inputs":[
                  {"name":"simulationService","label":"Simulation service","type":"STRING","required":true,"choices":[]},
                  {"name":"sequenceId","label":"Sequence ID","type":"STRING","required":true,"choices":[]}],
                 "outputs":{"report":"BYTE_ARRAY"},"additionalInputs":false,"timeout":true}
                """), simulation);
    }

    @Test
    void publishesOrderedItbChoicesAndDefaults() {
        JsonNode catalog = mapper.valueToTree(new StepDefinitionResource().definitions());
        JsonNode inputs = stepByType(catalog.required("steps"), "ITB").required("inputs");
        JsonNode execution = inputs.required(2);
        assertEquals("executionMode", execution.required("name").asText());
        assertEquals(mapper.createArrayNode().add("ASYNC").add("SYNC"), execution.required("choices"));
        assertEquals("ASYNC", execution.required("defaultValue").asText());

        JsonNode payload = inputs.required(3);
        assertEquals("itbPayloadMode", payload.required("name").asText());
        assertEquals(mapper.createArrayNode().add("FLAT").add("USER_INPUT_MAP"), payload.required("choices"));
        assertEquals("FLAT", payload.required("defaultValue").asText());
    }

    private JsonNode stepByType(JsonNode steps, String type) {
        return steps.valueStream().filter(step -> type.equals(step.required("type").asText()))
                .findFirst().orElseThrow();
    }
}
