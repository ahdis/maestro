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

package net.ihe.gazelle.maestro.transaction.step.business;

import net.ihe.gazelle.framework.modelvalidator.business.DefaultValidatorBuilderFactory;
import net.ihe.gazelle.framework.modelvalidator.business.ValidatorBuilder;
import net.ihe.gazelle.framework.modelvalidator.business.ValidatorBuilderFactory;
import net.ihe.gazelle.framework.modelvalidator.business.utils.AbstractValidator;
import net.ihe.gazelle.maestro.api.business.message.TransactionCompleted;
import net.ihe.gazelle.maestro.api.business.property.*;
import net.ihe.gazelle.maestro.api.business.test.*;
import net.ihe.gazelle.maestro.api.business.testreport.validator.PropertyInReportValidator;

import java.util.*;

/**
 * Validates submitted answers against the configured fields using the model-validator contract.
 */
final class TransactionCompletedValidator extends AbstractValidator<TransactionCompleted> {

    private final Map<String, SupportedInput> transactionFields;
    private final PropertyInReportValidator propertyValidator;

    TransactionCompletedValidator(List<SupportedInput> supportedInputs) {
        this(supportedInputs, DefaultValidatorBuilderFactory.INSTANCE);
    }

    TransactionCompletedValidator(List<SupportedInput> supportedInputs, ValidatorBuilderFactory factory) {
        super(factory);
        propertyValidator = new PropertyInReportValidator(factory);
        transactionFields = configuredFields(supportedInputs, factory);
    }

    @Override
    protected ValidatorBuilder<? extends TransactionCompleted> instantiateValidatorBuilder(ValidatorBuilderFactory factory) {
        return factory.getBuilder(TransactionCompleted.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void addRulesAndMembers(ValidatorBuilder<? extends TransactionCompleted> builder) {
        builder
                .addRule(this::areTransactionInputsKnownAndUnique, "Answers must reference configured fields without duplicates")
                .addRule(this::areTransactionInputTypesValid, "Answers must contain direct values matching their configured types")
                .addRule(this::areTransactionSelectionsValid, "Selections must belong to the configured possible values")
                .addRule(this::areRequiredTransactionFieldsAnswered, "Required interaction fields must have a value")
                .addMember("inputs",
                        response -> response.getInputs()
                                .stream()
                                .filter(Objects::nonNull)
                                .toList(),
                        propertyValidator::getAssembledValidatorBuilder
                );
    }

    /**
     * Validates the supplied supported inputs and indexes them by their identifiers.
     * A null list is treated as an empty list. Each input must be non-null, have a supported concrete type,
     * pass its corresponding input validator, and use an identifier that is unique within the configuration.
     *
     * @param supportedInputs the supported inputs to validate and configure, or null for no configured inputs
     * @param factory the validator builder factory used to create validators for each supported input type
     * @return an unmodifiable map of validated supported inputs keyed by their identifiers
     * @throws IllegalArgumentException if an input is null, has an unsupported type, is invalid, or duplicates another input identifier
     */
    private Map<String, SupportedInput> configuredFields(List<SupportedInput> supportedInputs, ValidatorBuilderFactory factory) {
        Map<String, SupportedInput> configured = new HashMap<>();
        for (SupportedInput field : supportedInputs == null ? List.<SupportedInput>of() : supportedInputs) {
            switch (field) {
                case null -> throw new IllegalArgumentException("Interaction field must not be null");
                case SupportedTextInput text -> new SupportedTextInputValidator(factory).assertValid(text);
                case SupportedBooleanInput bool -> new SupportedBooleanInputValidator(factory).assertValid(bool);
                case SupportedFileInput file -> new SupportedFileInputValidator(factory).assertValid(file);
                case SupportedValueSetInput selection -> new SupportedValueSetInputValidator(factory).assertValid(selection);
                case SupportedLinkInput link -> new SupportedLinkInputValidator(factory).assertValid(link);
                default -> throw new IllegalArgumentException("Unsupported interaction field type: " + field.getClass().getSimpleName());
            }
            if (configured.putIfAbsent(field.getId(), field) != null) {
                throw new IllegalArgumentException("Interaction field IDs must be unique");
            }
        }
        return Map.copyOf(configured);
    }

    /**
     * Determines whether every input in the completed transaction identifies a known configured field
     * and whether each input name appears only once.
     *
     * @param response the completed transaction containing the inputs to validate
     * @return true if all inputs are non-null, have a defined name, reference a configured field,
     *         and use a unique name within the response; false otherwise
     */
    private boolean areTransactionInputsKnownAndUnique(TransactionCompleted response) {
        Set<String> received = new HashSet<>();
        return response.getInputs().stream().allMatch(
                input -> input != null && input.isNameDefined()
                && transactionFields.containsKey(input.getName()) && received.add(input.getName())
        );
    }

    /**
     * Determines whether every input in the completed transaction has a concrete property type
     * matching the configured supported input with the same name and whether each non-null value
     * matches the expected Java value type for that property.
     *
     * @param response the completed transaction containing the inputs to validate
     * @return true if all inputs are non-null, have a defined non-reference name, correspond to a configured field,
     *         use the expected property implementation, and contain either a null value or a value of the expected type;
     *         false otherwise
     */
    private boolean areTransactionInputTypesValid(TransactionCompleted response) {
        return response.getInputs().stream().allMatch(input -> {
            if (input == null || !input.isNameDefined() || input.isReference()) {
                return false;
            }
            SupportedInput field = transactionFields.get(input.getName());
            if (field == null || !propertyType(field).isInstance(input)) {
                return false;
            }
            Object value = input.getValue();
            return value == null || input instanceof StringProperty && value instanceof String
                    || input instanceof BooleanProperty && value instanceof Boolean
                    || input instanceof ByteArrayProperty && value instanceof byte[]
                    || input instanceof LinkProperty && value instanceof String;
        });
    }

    /**
     * Determines whether each provided selection value is allowed by its configured text input.
     * Only non-null inputs with a defined name are checked. For configured text inputs that declare
     * possible values, a non-blank string value must be one of those possible values. Inputs without
     * a matching text configuration, without declared possible values, or without a non-blank string
     * value are considered valid by this check.
     *
     * @param response the completed transaction containing the input values to validate
     * @return true if all applicable text selections match their configured possible values; false otherwise
     */
    private boolean areTransactionSelectionsValid(TransactionCompleted response) {
        return response.getInputs().stream()
                .filter(Objects::nonNull)
                .filter(Property::isNameDefined)
                .allMatch(input -> {
                    SupportedInput field = transactionFields.get(input.getName());
                    if (field instanceof SupportedTextInput textField
                            && !textField.getPossibleValues().isEmpty()
                            && input.getValue() instanceof String text
                            && !text.isBlank()) {
                        return textField.getPossibleValues().contains(text);
                    }
                    return true;
                });
    }

    /**
     * Determines whether all configured required fields have been answered in the completed transaction.
     * An answer is considered present when a non-reference input with the corresponding name has a non-null
     * value, and string values are not blank.
     *
     * @param response the completed transaction containing the input values to check
     * @return true if every configured required field has a corresponding answered input; false otherwise
     */
    private boolean areRequiredTransactionFieldsAnswered(TransactionCompleted response) {
        Set<String> answered = new HashSet<>();
        for (Property input : response.getInputs()) {
            if (input != null && !input.isReference()) {
                Object value = input.getValue();
                if (value != null && !(value instanceof String text && text.isBlank())) {
                    answered.add(input.getName());
                }
            }
        }
        return transactionFields.values().stream().allMatch(
                field -> !field.isRequired() || answered.contains(field.getId())
        );
    }

    /**
     * Determines the property implementation class expected for the specified supported input type.
     *
     * @param field the supported input whose corresponding property type is to be resolved
     * @return the property implementation class associated with the supported input type
     * @throws IllegalArgumentException if the supported input type is not recognized
     */
    private Class<? extends Property> propertyType(SupportedInput field) {
        if (field instanceof SupportedTextInput || field instanceof SupportedValueSetInput) {
            return StringProperty.class;
        }
        if (field instanceof SupportedBooleanInput) {
            return BooleanProperty.class;
        }
        if (field instanceof SupportedFileInput) {
            return ByteArrayProperty.class;
        }
        if (field instanceof SupportedLinkInput) {
            return LinkProperty.class;
        }
        throw new IllegalArgumentException("Unsupported interaction field type: " + field.getClass().getSimpleName());
    }
}
