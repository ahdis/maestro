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

package net.ihe.gazelle.maestro.transaction.step.business;

import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionStepDefinitionTest {

    @Test
    void user_interaction_step_definition_test() {
        TransactionStepDefinition definition = new TransactionStepDefinition();
        assertEquals(TransactionStepDefinition.TYPE, definition.getType());
        assertEquals(8, definition.getSupportedInputs().size());
        assertThat(definition.getSupportedInputs(), hasItem(hasProperty("id", equalTo(TransactionStepDefinition.FROM))));
        assertThat(definition.getSupportedInputs(), hasItem(hasProperty("id", equalTo(TransactionStepDefinition.TO))));
        assertThat(definition.getSupportedInputs(), hasItem(hasProperty("id", equalTo(TransactionStepDefinition.TRANSACTION_ID))));
        assertThat(definition.getSupportedInputs(), hasItem(hasProperty("id", equalTo(TransactionStepDefinition.OPERATION_ID))));
        assertThat(definition.getSupportedInputs(), hasItem(hasProperty("id", equalTo(TransactionStepDefinition.REQUEST))));
        assertThat(definition.getSupportedInputs(), hasItem(hasProperty("id", equalTo(TransactionStepDefinition.RESPONSE))));
        assertThat(definition.getSupportedInputs(), hasItem(hasProperty("id", equalTo(TransactionStepDefinition.TRANSACTION_INPUTS))));
        assertThat(definition.getSupportedInputs(), hasItem(hasProperty("id", equalTo(TransactionStepDefinition.IS_SECURED))));
        assertTrue(definition.getOutputsDefinition().isEmpty());
    }
}
