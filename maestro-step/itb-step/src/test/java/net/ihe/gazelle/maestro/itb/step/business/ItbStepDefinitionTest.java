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
package net.ihe.gazelle.maestro.itb.step.business;

import net.ihe.gazelle.maestro.api.business.property.ByteArrayProperty;
import net.ihe.gazelle.maestro.api.business.test.SupportedInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedTextInput;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItbStepDefinitionTest {

    @Test
    void describesItbInputsAndOutputs() {
        ItbStepDefinition definition = new ItbStepDefinition();
        assertEquals(ItbStepDefinition.TYPE, definition.getType());
        List<SupportedInput> inputs = definition.getSupportedInputs();
        assertEquals(List.of("testCase", "actorID", "executionMode", "itbPayloadMode", "systemID"),
                inputs.stream().map(SupportedInput::getId).toList());
        assertTrue(inputs.getLast().isRequired());

        SupportedTextInput execution = assertInstanceOf(SupportedTextInput.class, inputs.get(2));
        assertEquals(List.of("ASYNC", "SYNC"), execution.getPossibleValues());
        assertEquals("ASYNC", execution.getDefaultValue());
        SupportedTextInput payload = assertInstanceOf(SupportedTextInput.class, inputs.get(3));
        assertEquals(List.of("FLAT", "USER_INPUT_MAP"), payload.getPossibleValues());
        assertEquals("FLAT", payload.getDefaultValue());

        assertEquals(3, definition.getOutputsDefinition().size());
        assertEquals(ByteArrayProperty.class, definition.getOutputsDefinition().get(ItbStepDefinition.XML_REPORT));
        assertEquals(ByteArrayProperty.class, definition.getOutputsDefinition().get(ItbStepDefinition.PDF_REPORT));
        assertEquals(ByteArrayProperty.class, definition.getOutputsDefinition().get(ItbStepDefinition.LOGS));
    }
}
