package net.ihe.gazelle.maestro.quarkus.ws;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.Path;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StepDefinitionResourceTest {
    @Test
    void versionOnePublishesOnlyExecutionMetadata() throws Exception {
        assertEquals("/v1/step-definitions", StepDefinitionResource.class.getAnnotation(Path.class).value());
        var mapper = new ObjectMapper().setSerializationInclusion(JsonInclude.Include.NON_NULL);
        var catalog = mapper.valueToTree(new StepDefinitionResource().definitions());
        assertEquals(Set.of("version", "steps"), catalog.properties().stream()
                .map(java.util.Map.Entry::getKey).collect(java.util.stream.Collectors.toSet()));
        assertEquals(1, catalog.required("version").intValue());
        var steps = catalog.required("steps");
        assertTrue(steps.isArray() && !steps.isEmpty());
        for (var step : steps) {
            assertEquals(5, step.size());
            assertTrue(step.required("type").isTextual());
            assertTrue(step.required("inputs").isArray());
            assertTrue(step.required("outputs").isObject());
            assertTrue(step.required("additionalInputs").isBoolean());
            assertTrue(step.required("timeout").isBoolean());
            for (var field : step.get("inputs")) {
                assertEquals(field.has("defaultValue") ? 6 : 5, field.size());
                assertTrue(field.required("name").isTextual());
                assertTrue(field.required("label").isTextual());
                assertTrue(field.required("type").isTextual());
                assertTrue(field.required("required").isBoolean());
                assertTrue(field.required("choices").isArray());
                if (field.has("defaultValue")) assertTrue(field.get("defaultValue").isTextual());
            }
        }
        var simulation = steps.valueStream().filter(step -> "SIMULATION".equals(step.get("type").asText()))
                .findFirst().orElseThrow();
        assertEquals(mapper.readTree("""
                {"type":"SIMULATION","inputs":[
                  {"name":"simulationService","label":"Simulation service","type":"STRING","required":true,"choices":[]},
                  {"name":"sequenceId","label":"Sequence ID","type":"STRING","required":true,"choices":[]}],
                 "outputs":{"report":"BYTE_ARRAY"},"additionalInputs":false,"timeout":true}
                """), simulation);
    }
}
