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

package net.ihe.gazelle.maestro.api.business.test;

import net.ihe.gazelle.maestro.api.business.grading.GradingStepDefinition;
import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.framework.modelvalidator.business.ValidatorBuilder;
import net.ihe.gazelle.framework.modelvalidator.business.ValidatorBuilderFactory;
import net.ihe.gazelle.framework.modelvalidator.business.utils.AbstractValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * Validator for the {@link Test} class that ensures specific validation rules are applied.
 */
public class TestValidator extends AbstractValidator<Test> {

    private final StepValidator stepValidator;
    private final List<SupportedInputValidator<?>> supportedInputValidators;

    /**
     * Default constructor.
     */
    public TestValidator() {
        super();
        this.stepValidator = new StepValidator();
        this.supportedInputValidators = SupportedInputValidators.getAllSupportedInputValidators();
    }

    /**
     * Constructs a {@code TestValidator} using the specified {@link ValidatorBuilderFactory}.
     *
     * @param validatorBuilderFactory The factory used to create {@link ValidatorBuilder} instances
     *                                for the {@code TestValidator} and its associated components.
     */
    public TestValidator(ValidatorBuilderFactory validatorBuilderFactory) {
        super(validatorBuilderFactory);
        this.stepValidator = new StepValidator(validatorBuilderFactory);
        this.supportedInputValidators = SupportedInputValidators.getAllSupportedInputValidators(validatorBuilderFactory);
    }

    @Override
    protected ValidatorBuilder<? extends Test> instantiateValidatorBuilder(
            ValidatorBuilderFactory validatorBuilderFactory) {
        return validatorBuilderFactory.getBuilder(Test.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void addRulesAndMembers(ValidatorBuilder<? extends Test> validatorBuilder) {
        String steps = "steps";
        validatorBuilder
                .addRule(Test::isIdDefined,"ID must be set",
                        actualValueSupplier("id", Test::getId))
                .addRule(Test::isNameDefined, "Name must be set and not empty",
                        actualValueSupplier("name", Test::getName))
                .addRule(Test::isGradingMethodDefined, "The grading method must be defined",
                        actualValueSupplier("gradingMethod", Test::getGradingMethod))
                .addRule(Test::atLeastOneStep, "Test must contain at least one step",
                        actualValueSupplier(steps, test -> test.getSteps().size()))
                .addRule(Test::areStepsUnique, "Steps must be unique",
                        actualValueSupplier(steps, this::getDuplicateStepNames))
                .addRule(Test::areOutputAliasesUnique,
                        "Output aliases must be unique and must not reuse a supported input ID",
                        actualValueSupplier("steps.outputMappings", this::getDuplicateOutputAliases))
                .addRule(Test::automatedTestShallNotHaveGradingStep,
                        "Automated tests must not have a grading step",
                        actualValueSupplier("steps", this::getGradingStepNames))
                .addRule(Test::monitoredTestShallHaveGradingStepAsLast,
                        "Monitored and self assessed tests must have a grading step as their last step",
                        actualValueSupplier("steps.type", this::getLastStepType))
                .addRule(Test::referencePropertiesShallPointExistingInput,
                        "Every reference property in the configured steps must point to an existing supported input",
                        actualValueSupplier("steps.properties", this::getInvalidReferences))
                .addMember(steps, Test::getSteps, stepValidator::getAssembledValidatorBuilder)
                .addMember("supportedInputs", Test::getSupportedInputs,
                        SupportedInputValidators.getAssembledSuppliers(supportedInputValidators)
                );
    }

    /**
     * Gets the names of steps that occur more than once in a test.
     *
     * @param test the test whose duplicate step names are being collected
     * @return each duplicated step name once, in the order it first repeats
     */
    private List<String> getDuplicateStepNames(Test test) {
        List<String> seenNames = new ArrayList<>();
        List<String> duplicateNames = new ArrayList<>();
        for (Step step : test.getSteps()) {
            String name = step.getName();
            if (seenNames.contains(name)) {
                if (!duplicateNames.contains(name)) {
                    duplicateNames.add(name);
                }
            } else {
                seenNames.add(name);
            }
        }
        return duplicateNames;
    }

    private List<String> getDuplicateOutputAliases(Test test) {
        List<String> duplicateAliases = new ArrayList<>();
        List<String> seenAliases = new ArrayList<>();
        List<String> inputIds = test.getSupportedInputs().stream()
                .filter(input -> input != null && input.getId() != null)
                .map(SupportedInput::getId)
                .toList();
        for (Step step : test.getSteps()) {
            for (String alias : step.getOutputMappings().values()) {
                if ((seenAliases.contains(alias) || inputIds.contains(alias))
                        && !duplicateAliases.contains(alias)) {
                    duplicateAliases.add(alias);
                    }

                seenAliases.add(alias);
            }
        }
        return duplicateAliases;
    }

    private List<String> getGradingStepNames(Test test) {
        List<String> gradingStepNames = new ArrayList<>();
        test.getSteps().forEach(step -> {
            if (GradingStepDefinition.TYPE.equals(step.getType())) {
                gradingStepNames.add(step.getName());
            }
        });
        return gradingStepNames;
    }

    private String getLastStepType(Test test) {
        List<Step> steps = test.getSteps();
        return steps.isEmpty() ? null : steps.getLast().getType();
    }

    private List<String> getInvalidReferences(Test test) {
        List<String> invalidReferences = new ArrayList<>();
        List<String> inputIds = test.getSupportedInputs().stream()
                .filter(input -> input != null && input.getId() != null)
                .map(SupportedInput::getId)
                .toList();
        List<String> outputAliases = new ArrayList<>();
        for (Step step : test.getSteps()) {
            outputAliases.addAll(step.getOutputMappings().values());
        }
        for (Step step : test.getSteps()) {
            for (Property property : step.getProperties()) {
                if (property.isReference() && !inputIds.contains(property.getReferenceName())
                        && !outputAliases.contains(property.getReferenceName())) {
                    invalidReferences.add(step.getName() + "." + property.getName()
                            + " -> " + property.getReferenceName());
                }
            }
        }
        return invalidReferences;
    }

}
