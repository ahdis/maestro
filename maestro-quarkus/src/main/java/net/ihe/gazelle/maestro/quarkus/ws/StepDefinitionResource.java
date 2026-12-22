package net.ihe.gazelle.maestro.quarkus.ws;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import net.ihe.gazelle.maestro.api.business.property.ByteArrayProperty;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.SupportedFileInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedTextInput;
import net.ihe.gazelle.maestro.spi.business.StepDefinition;
import net.ihe.gazelle.maestro.spi.technical.StepExecutorFactory;

import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.TreeMap;

/** Version 1 exposes execution metadata only. Keep discovery and UI configuration in consumers. */
@Path("/v1/step-definitions")
@Produces(MediaType.APPLICATION_JSON)
@PermitAll
public class StepDefinitionResource {
    public record Field(@JsonProperty("name") String name, @JsonProperty("label") String label, @JsonProperty("type") String type, @JsonProperty("required") boolean required,
                        @JsonProperty("choices") List<String> choices, @JsonProperty("defaultValue") String defaultValue) {}
    public record Descriptor(@JsonProperty("type") String type, @JsonProperty("inputs") List<Field> inputs, @JsonProperty("outputs") Map<String, String> outputs,
                             @JsonProperty("additionalInputs") boolean additionalInputs,
                             @JsonProperty("timeout") boolean timeout) {}
    public record Catalog(@JsonProperty("version") int version, @JsonProperty("steps") List<Descriptor> steps) {}

    @GET
    public Catalog definitions() {
        Map<String, Descriptor> steps = new TreeMap<>();
        for (StepExecutorFactory factory : ServiceLoader.load(StepExecutorFactory.class)) {
            factory.getStepDefinition().ifPresent(step -> {
                if (!factory.getSupportedStep().equals(step.getType())
                        || steps.putIfAbsent(step.getType(), describe(step)) != null) {
                    throw new IllegalStateException("Conflicting definition for " + step.getType());
                }
            });
        }
        return new Catalog(1, List.copyOf(steps.values()));
    }

    private static Descriptor describe(StepDefinition step) {
        List<Field> inputs = step.getSupportedInputs().stream().map(input -> {
            String type = switch (input) {
                case SupportedFileInput file -> "BYTE_ARRAY";
                case SupportedTextInput text -> "STRING";
                default -> throw new IllegalArgumentException("Unsupported input " + input.getId());
            };
            var options = step.inputEnums().get(input.getId());
            List<String> choices = options == null ? List.of()
                    : java.util.Arrays.stream(options.getEnumConstants()).map(Enum::name).toList();
            return new Field(input.getId(), input.getLabel(), type, input.isRequired(), choices,
                    step.inputDefaults().get(input.getId()));
        }).toList();
        Map<String, String> outputs = new TreeMap<>();
        step.getOutputsDefinition().forEach((name, type) -> {
            if (type == ByteArrayProperty.class) outputs.put(name, "BYTE_ARRAY");
            else if (type == StringProperty.class) outputs.put(name, "STRING");
            else throw new IllegalArgumentException("Unsupported output " + name);
        });
        return new Descriptor(step.getType(), inputs, outputs, step.acceptsAdditionalInputs(), step.supportsTimeout());
    }
}
