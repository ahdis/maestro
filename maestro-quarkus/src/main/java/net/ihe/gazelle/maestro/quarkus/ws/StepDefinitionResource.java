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

    /**
     * Describes one input in declaration order.
     *
     * @param name property ID used during execution
     * @param label human-readable input name
     * @param type property type
     * @param required whether the caller must supply a value
     * @param choices allowed values, empty for an unrestricted input
     * @param defaultValue fallback when the input is omitted, or null if none is defined
     */
    public record Field(
            @JsonProperty("name") String name,
            @JsonProperty("label") String label,
            @JsonProperty("type") String type,
            @JsonProperty("required") boolean required,
            @JsonProperty("choices") List<String> choices,
            @JsonProperty("defaultValue") String defaultValue) {}

    /**
     * Describes the execution contract for one step type.
     *
     * @param type step identifier
     * @param inputs declared inputs
     * @param outputs output names mapped to property types
     * @param additionalInputs whether undeclared inputs are accepted
     * @param timeout whether callers can configure a timeout
     */
    public record Descriptor(
            @JsonProperty("type") String type,
            @JsonProperty("inputs") List<Field> inputs,
            @JsonProperty("outputs") Map<String, String> outputs,
            @JsonProperty("additionalInputs") boolean additionalInputs,
            @JsonProperty("timeout") boolean timeout) {}

    /**
     * Groups the step definitions exposed by the installed factories.
     *
     * @param version format version of the discovery response
     * @param steps definitions ordered by step type
     */
    public record Catalog(@JsonProperty("version") int version, @JsonProperty("steps") List<Descriptor> steps) {}

    /** Creates the resource for the JAX-RS runtime. */
    public StepDefinitionResource() { /* No dependencies. */ }

    /**
     * Discovers steps without starting a test run.
     *
     * @return the versioned catalog of advertised steps
     * @throws IllegalStateException if a definition conflicts with another definition or its factory
     * @throws IllegalArgumentException if the catalog cannot represent an input or output type
     */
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
        Map<String, List<String>> inputChoices = step.inputChoices();
        Map<String, String> inputDefaults = step.inputDefaults();
        List<Field> inputs = step.getSupportedInputs().stream().map(input -> {
            String type = switch (input) {
                case SupportedFileInput _ -> "BYTE_ARRAY";
                case SupportedTextInput _ -> "STRING";
                default -> throw new IllegalArgumentException("Unsupported input " + input.getId());
            };
            List<String> choices = inputChoices.getOrDefault(input.getId(), List.of());
            return new Field(input.getId(), input.getLabel(), type, input.isRequired(), choices,
                    inputDefaults.get(input.getId()));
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
