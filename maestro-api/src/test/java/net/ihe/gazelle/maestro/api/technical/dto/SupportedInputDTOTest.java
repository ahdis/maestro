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

package net.ihe.gazelle.maestro.api.technical.dto;

import net.ihe.gazelle.maestro.api.business.test.GradingMethod;
import net.ihe.gazelle.maestro.api.business.test.SupportedBooleanInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedFileInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedLinkInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedTextInput;
import net.ihe.gazelle.maestro.api.business.test.SupportedValueSetInput;
import net.ihe.gazelle.maestro.api.technical.dto.test.TestDTO;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import net.ihe.gazelle.modelmarshaller.technical.serialization.TextSerDes;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SupportedInputDTOTest {

    private static final TextSerDes SER_DES = new JacksonSerDes();

    @SuppressWarnings("unchecked")
    @Test
    void shouldSerializeAllSupportedInputKinds() {
        String json = SER_DES.serializeAsString(new TestDTO(testWithEverySupportedInput()));

        Map<String, Object> payload = SER_DES.deserialize(json, Map.class);
        List<Map<String, Object>> inputs = (List<Map<String, Object>>) payload.get("supportedInputs");

        assertNotNull(inputs);
        assertEquals(List.of("BOOLEAN", "FILE", "LINK", "TEXT", "VALUE_SET"),
                inputs.stream().map(input -> input.get("type")).toList());

        assertEquals(true, inputOfType(inputs, "BOOLEAN").get("defaultValue"));
        assertEquals("input.txt", inputOfType(inputs, "FILE").get("id"));
        assertEquals("https://example.org", inputOfType(inputs, "LINK").get("label"));
        assertEquals(List.of("red", "blue"), inputOfType(inputs, "TEXT").get("possibleValues"));
        assertEquals("colors", inputOfType(inputs, "VALUE_SET").get("valueSetId"));
    }

    @Test
    void shouldDeserializeAllSupportedInputKinds() {
        String json = """
                {
                  "id": "test-with-all-inputs",
                  "name": "Test with all supported inputs",
                  "gradingMethod": "AUTOMATED",
                  "supportedInputs": [
                    {"type": "BOOLEAN", "id": "confirm", "label": "Confirm", "required": true, "defaultValue": true},
                    {"type": "FILE", "id": "input.txt", "label": "File", "required": true},
                    {"type": "LINK", "id": "url", "label": "https://example.org", "required": false},
                    {"type": "TEXT", "id": "color", "label": "Color", "required": true,
                     "possibleValues": ["red", "blue"], "defaultValue": "red"},
                    {"type": "VALUE_SET", "id": "color-code", "label": "Color code", "required": true,
                     "valueSetId": "colors", "defaultValue": "red"}
                  ]
                }
                """;

        net.ihe.gazelle.maestro.api.business.test.Test restored =
                SER_DES.deserialize(json, TestDTO.class).getBusinessObject();
        List<SupportedInput> inputs = restored.getSupportedInputs();

        assertEquals(5, inputs.size());

        SupportedBooleanInput booleanInput = assertInstanceOf(SupportedBooleanInput.class, inputs.getFirst());
        assertEquals("confirm", booleanInput.getId());
        assertEquals("Confirm", booleanInput.getLabel());
        assertTrue(booleanInput.isRequired());
        assertTrue(booleanInput.getDefaultValue());

        SupportedFileInput fileInput = assertInstanceOf(SupportedFileInput.class, inputs.get(1));
        assertEquals("input.txt", fileInput.getId());
        assertEquals("File", fileInput.getLabel());

        SupportedLinkInput linkInput = assertInstanceOf(SupportedLinkInput.class, inputs.get(2));
        assertEquals("url", linkInput.getId());
        assertEquals("https://example.org", linkInput.getLabel());

        SupportedTextInput textInput = assertInstanceOf(SupportedTextInput.class, inputs.get(3));
        assertEquals(List.of("red", "blue"), textInput.getPossibleValues());
        assertEquals("red", textInput.getDefaultValue());

        SupportedValueSetInput valueSetInput = assertInstanceOf(SupportedValueSetInput.class, inputs.get(4));
        assertEquals("colors", valueSetInput.getValueSetId());
        assertEquals("red", valueSetInput.getDefaultValue());
    }

    private static net.ihe.gazelle.maestro.api.business.test.Test testWithEverySupportedInput() {
        SupportedTextInput textInput = new SupportedTextInput();
        textInput.setId("color");
        textInput.setLabel("Color");
        textInput.setRequired(true);
        textInput.setPossibleValues(List.of("red", "blue"));
        textInput.setDefaultValue("red");

        SupportedBooleanInput booleanInput = new SupportedBooleanInput();
        booleanInput.setId("confirm");
        booleanInput.setLabel("Confirm");
        booleanInput.setRequired(true);
        booleanInput.setDefaultValue(true);

        SupportedFileInput fileInput = new SupportedFileInput();
        fileInput.setId("input.txt");
        fileInput.setLabel("File");
        fileInput.setRequired(true);

        SupportedLinkInput linkInput = new SupportedLinkInput();
        linkInput.setId("url");
        linkInput.setLabel("https://example.org");

        SupportedValueSetInput valueSetInput = new SupportedValueSetInput();
        valueSetInput.setId("color-code");
        valueSetInput.setLabel("Color code");
        valueSetInput.setRequired(true);
        valueSetInput.setValueSetId("colors");
        valueSetInput.setDefaultValue("red");

        return new net.ihe.gazelle.maestro.api.business.test.Test()
                .setId("test-with-all-inputs")
                .setName("Test with all supported inputs")
                .setGradingMethod(GradingMethod.AUTOMATED)
                .setSupportedInputs(List.of(booleanInput, fileInput, linkInput, textInput, valueSetInput));
    }

    private static Map<String, Object> inputOfType(List<Map<String, Object>> inputs, String type) {
        return inputs.stream()
                .filter(input -> type.equals(input.get("type")))
                .findFirst()
                .orElseThrow();
    }
}
