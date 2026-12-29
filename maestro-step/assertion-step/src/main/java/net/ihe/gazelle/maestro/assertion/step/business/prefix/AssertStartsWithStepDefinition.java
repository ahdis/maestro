package net.ihe.gazelle.maestro.assertion.step.business.prefix;

import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.SupportedInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedTextInput;
import net.ihe.gazelle.maestro.spi.business.StepDefinition;

import java.io.Serial;
import java.util.List;
import java.util.Map;

/** Checks a case-sensitive prefix, for example the namespace of an identifier. */
public final class AssertStartsWithStepDefinition implements StepDefinition {
    @Serial
    private static final long serialVersionUID = 1L;
    /** Step type used by the executor factory and the discovery endpoint. */
    public static final String TYPE = "ASSERT_STARTS_WITH";
    static final String PREFIX = "prefix";
    static final String ACTUAL = "actual";
    static final String FAILURE_MESSAGE = "failureMessage";

    /** Defines the required prefix and actual value for discovery. */
    public AssertStartsWithStepDefinition() { /* No dependencies. */ }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public List<SupportedInput> getSupportedInputs() {
        return List.of(
                new SupportedTextInput().setId(PREFIX).setLabel("Expected prefix").setRequired(true),
                new SupportedTextInput().setId(ACTUAL).setLabel("Actual value").setRequired(true));
    }

    @Override
    public Map<String, Class<? extends Property>> getOutputsDefinition() {
        return Map.of(FAILURE_MESSAGE, StringProperty.class);
    }
}
