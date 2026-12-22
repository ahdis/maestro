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
import net.ihe.gazelle.framework.modelvalidator.business.ObjectResult;
import net.ihe.gazelle.framework.modelvalidator.business.Validator;
import net.ihe.gazelle.maestro.api.business.message.TransactionCompleted;
import net.ihe.gazelle.maestro.api.business.property.BooleanProperty;
import net.ihe.gazelle.maestro.api.business.property.LinkProperty;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.SupportedBooleanInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedLinkInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedTextInput;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionResponseValidatorTest {

    @Test
    void rejectsNullFieldDefinitionsAsInvalidConfiguration() {
        List<SupportedInput> invalidFields = Collections.singletonList(null);
        assertThrows(IllegalArgumentException.class, () -> new TransactionCompletedValidator(invalidFields));
    }

    @Test
    void implementsFrameworkContractAndCollectsIndependentFailures() {
        Validator<TransactionCompleted> validator = new TransactionCompletedValidator(List.of(
                new SupportedTextInput()
                        .setId("patientId")
                        .setLabel("Patient")
                        .setRequired(true)
        ));
        TransactionCompleted response = new TransactionCompleted()
                .addInput(new StringProperty("unknown", "value"));
        ObjectResult result = assertDoesNotThrow(() -> validator.validate(response));
        assertFalse(result.isValid());
        assertTrue(result.getAllInvalidRules().size() >= 2);
        assertThrows(IllegalArgumentException.class, () -> result.orThrow(IllegalArgumentException::new));
    }

    @Test
    void acceptsFalseAndUnansweredOptionalFieldsWithProvidedFactory() {
        TransactionCompletedValidator validator = new TransactionCompletedValidator(List.of(
                new SupportedBooleanInput()
                        .setId("consent")
                        .setLabel("Consent")
                        .setRequired(true),
                new SupportedLinkInput()
                        .setId("link")
                        .setLabel("Link"),
                new SupportedTextInput()
                        .setId("optional")
                        .setLabel("Optional")),
                DefaultValidatorBuilderFactory.INSTANCE);
        TransactionCompleted response = new TransactionCompleted()
                .addInput(new BooleanProperty("consent", false))
                .addInput(new LinkProperty("link", "/test"))
                .addInput(new StringProperty("optional", null));
        assertTrue(validator.validate(response).isValid());
    }

    @Test
    void malformedNamesAndNullEntriesProduceResultsInsteadOfThrowing() {
        TransactionCompletedValidator validator = new TransactionCompletedValidator(List.of());
        TransactionCompleted unnamed = new TransactionCompleted().addInput(new StringProperty(null, "value"));
        assertFalse(assertDoesNotThrow(() -> validator.validate(unnamed)).isValid());
        TransactionCompleted nullEntry = new TransactionCompleted().addInput(null);
        assertFalse(assertDoesNotThrow(() -> validator.validate(nullEntry)).isValid());
    }
}
