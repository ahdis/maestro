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

package net.ihe.gazelle.maestro.api.business.test;

import net.ihe.gazelle.maestro.api.business.grading.GradingStepDefinition;
import net.ihe.gazelle.maestro.api.business.property.Property;

import java.io.Serial;
import java.io.Serializable;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * A structure contains in TestRun defining TestRun's steps.
 * <p>
 * - <b>id</b> TestRun id - <b>name</b> a string of test name - <b>steps</b> a list of step
 * </p>
 * {@link Step}
 */
public class Test implements Serializable {

    @Serial
    private static final long serialVersionUID = -7394123287397209441L;

    /**
     * Default timeout for step runs in milliseconds.
     */
    public static final long TEST_DEFAULT_TIMEOUT_MILLIS = Duration.ofDays(7).toMillis();

    /**
     * The id of the test.
     */
    private String id;

    /**
     * The name of the test.
     */
    private String name;

    /**
     * The grading method of the test.
     */
    private GradingMethod gradingMethod;

    /**
     * The steps of the test.
     */
    private List<Step> steps;

    /**
     * The list of supported inputs.
     */
    private List<SupportedInput> supportedInputs;

    /**
     * Default constructor
     */
    public Test() {
        gradingMethod = GradingMethod.AUTOMATED;
        steps = new ArrayList<>();
        supportedInputs = new ArrayList<>();
    }

    /**
     * Retrieves the identifier associated with this instance.
     *
     * @return the identifier of this instance as a string
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the identifier for this instance.
     *
     * @param id the identifier to be set for this instance
     * @return the current instance of the Test class
     */
    public Test setId(String id) {
        this.id = id;
        return this;
    }

    /**
     * Retrieves the name associated with this instance.
     *
     * @return the name of this instance as a string
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name for this instance.
     *
     * @param name the name to be set for this instance
     * @return the current instance of the Test class
     */
    public Test setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * Retrieves the grading method associated with this instance.
     *
     * @return the grading method of this instance as a {@code GradingMethod} enum.
     */
    public GradingMethod getGradingMethod() {
        return gradingMethod;
    }

    /**
     * Sets the grading method for this instance.
     *
     * @param gradingMethod the grading method to be set for this instance
     * @return the current instance of the Test class
     */
    public Test setGradingMethod(GradingMethod gradingMethod) {
        this.gradingMethod = gradingMethod;
        return this;
    }

    /**
     * Retrieves the list of supported inputs for this instance.
     *
     * @return a new {@code List<SupportedInput>} containing the supported inputs
     */
    public List<SupportedInput> getSupportedInputs() {
        return new ArrayList<>(supportedInputs);
    }

    /**
     * Sets the list of supported inputs for this instance.
     *
     * @param supportedInputs the list of supported inputs to be set for this instance,
     *                        represented as {@code List<SupportedInput>}
     * @return the current instance of the {@code Test} class for method chaining
     */
    public Test setSupportedInputs(List<SupportedInput> supportedInputs) {
        this.supportedInputs = supportedInputs != null
                ? new ArrayList<>(supportedInputs)
                : new ArrayList<>();
        return this;
    }

    /**
     * Adds a supported input to the list of supported inputs for the current instance.
     *
     * @param supportedInput the supported input to be added, represented as an instance of {@code SupportedInput}
     * @return the current instance of the {@code Test} class for method chaining
     */
    public Test addSupportedInput(SupportedInput supportedInput) {
        this.supportedInputs.add(supportedInput);
        return this;
    }

    /**
     * Retrieves the list of steps associated with this instance.
     *
     * @return a list of steps represented as {@code List<Step>}. The returned list is a copy
     * of the internal list to ensure immutability.
     */
    public List<Step> getSteps() {
        return new ArrayList<>(steps);
    }

    /**
     * Sets the list of steps for this instance.
     *
     * @param steps the list of steps to be set for this instance. This list represents
     *              {@code List<Step>} objects.
     * @return the current instance of the {@code Test} class for method chaining.
     */
    public Test setSteps(List<Step> steps) {
        this.steps = steps != null ? new ArrayList<>(steps) : new ArrayList<>();
        return this;
    }

    /**
     * Adds a step to the list of steps associated with this instance.
     *
     * @param step the step to be added, represented as an instance of the {@code Step} class
     * @return the current instance of the {@code Test} class
     */
    public Test addStep(Step step) {
        steps.add(step);
        return this;
    }

    /**
     * Determines whether the identifier for this instance is defined and not blank.
     *
     * @return true if the identifier is neither null nor blank, false otherwise
     */
    public boolean isIdDefined() {
        return id != null && !id.isBlank();
    }

    /**
     * Determines whether the name for this instance is defined and not blank.
     *
     * @return true if the name is neither null nor blank, false otherwise
     */
    public boolean isNameDefined() {
        return name != null && !name.isBlank();
    }

    /**
     * Checks whether the grading method for this instance is defined.
     *
     * @return true if the grading method is not null, false otherwise
     */
    public boolean isGradingMethodDefined() {
        return gradingMethod != null;
    }

    /**
     * Checks whether there is at least one step associated with this instance.
     *
     * @return true if the steps list is not null and contains at least one element, false otherwise
     */
    public boolean atLeastOneStep() {
        return steps != null && !steps.isEmpty();
    }

    /**
     * Determines whether all steps associated with this instance have unique names.
     *
     * @return true if all step names are unique, false if there is any duplicate step name
     */
    public boolean areStepsUnique() {
        List<String> names = new ArrayList<>();
        for (Step step : steps) {
            if (!names.contains(step.getName())) {
                names.add(step.getName());
            } else {
                return false;
            }
        }
        return true;
    }

    /**
     * Determines whether this test satisfies the rule that automated tests must not contain a grading step.
     *
     * @return true if the grading method is not automated, or if no step has the grading step type; false otherwise
     */
    public boolean automatedTestShallNotHaveGradingStep() {
        return !GradingMethod.AUTOMATED.equals(gradingMethod)
                || steps.stream().noneMatch(step -> GradingStepDefinition.TYPE.equals(step.getType()));

    }

    /**
     * Determines whether this test satisfies the rule that a monitored test must have
     * a grading step as its final step. Automated tests are considered compliant with
     * this rule.
     *
     * @return true if the grading method is automated, or if the last step is a grading step; false otherwise
     */
    public boolean monitoredTestShallHaveGradingStepAsLast() {
        return GradingMethod.AUTOMATED.equals(gradingMethod)
                || GradingStepDefinition.TYPE.equals(steps.getLast().getType());
    }

    /**
     * Determines whether every reference property in the configured steps points to an existing supported input.
     *
     * @return true if each reference property has a reference name matching a supported input identifier, false otherwise
     */
    public boolean referencePropertiesShallPointExistingInput() {
        Set<String> outputAliases = steps.stream()
                .flatMap(step -> step.getOutputMappings().values().stream())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        for (Step step : steps) {
            for (Property property : step.getProperties()) {
                if (property.isReference()
                        && supportedInputs.stream().noneMatch(
                        supportedInput -> supportedInput.getId().equals(property.getReferenceName()))
                        && outputAliases.stream().noneMatch(
                                outputMapping -> outputMapping.equals(property.getReferenceName()))
                ) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Determines whether every output alias is published once and does not shadow a supported input.
     * Recording links a consumer to its producer by alias, so a reused alias would be ambiguous.
     *
     * @return true if all output aliases are distinct from each other and from supported input IDs
     */
    public boolean areOutputAliasesUnique() {
        Set<String> names = new HashSet<>();
        if (supportedInputs != null) {
            supportedInputs.stream()
                    .filter(Objects::nonNull)
                    .map(SupportedInput::getId)
                    .filter(Objects::nonNull)
                    .forEach(names::add);
        }
        if (steps == null) {
            return true;
        }
        for (Step step : steps) {
            if (step == null) {
                continue;
            }
            for (String alias : step.getOutputMappings().values()) {
                if (!names.add(alias)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Determines whether the output aliases produced by this test's steps are disjoint from the specified input names.
     *
     * @param inputNames the collection of input names to compare against the step output aliases
     * @return true if there are no steps, or if none of the step output aliases are contained in the specified input names; false otherwise
     */
    public boolean areOutputAliasesDisjointFrom(Collection<String> inputNames) {
        if (steps == null) {
            return true;
        }
        return steps.stream().filter(Objects::nonNull)
                .flatMap(step -> step.getOutputMappings().values().stream())
                .noneMatch(inputNames::contains);
    }

    public boolean automatedGradingMethodShallNotHaveGradingStep() {
        return !GradingMethod.AUTOMATED.equals(gradingMethod)
                || steps.stream().noneMatch(step -> "GRADING".equals(step.getType()));
    }

    public boolean manualGradingMethodShallHaveGradingStep() {
        return GradingMethod.AUTOMATED.equals(gradingMethod)
                || steps.stream().anyMatch(step -> "GRADING".equals(step.getType()));
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Test test)) {
            return false;
        }
        return Objects.equals(id, test.id)
                && Objects.equals(name, test.name)
                && Objects.equals(gradingMethod, test.gradingMethod)
                && Objects.equals(steps, test.steps)
                && Objects.equals(supportedInputs, test.supportedInputs);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, gradingMethod, steps, supportedInputs);
    }
}

