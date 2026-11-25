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

package net.ihe.gazelle.maestro.userinteraction.step.technical;

import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.test.SupportedTextInput;
import net.ihe.gazelle.maestro.api.technical.dto.test.SupportedTextInputDTO;
import net.ihe.gazelle.maestro.userinteraction.step.business.UserInteractionStepDefinition;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import net.ihe.gazelle.modelmarshaller.technical.serialization.TextSerDes;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class UserInteractionStepDTOTest {

    private static final TextSerDes SER_DES = new JacksonSerDes();

    @Test
    void shouldSerializeAndDeserializeUserInteractionStep() {
        UserInteractionStepDTO original = new UserInteractionStepDTO(new Step()
                .setType(UserInteractionStepDefinition.TYPE));
        original.setInteractionTitle("interaction title");
        original.setMessage("interaction message");
        original.setInteractionInputs(List.of(new SupportedTextInputDTO(new SupportedTextInput()
                .setId("input-id")
                .setLabel("Input label")
                .setRequired(true)
                .setDefaultValue("default value"))));
        Step step = original.getBusinessObject();

        String serialized = SER_DES.serializeAsString(original);
        UserInteractionStepDTO deserialized = SER_DES.deserialize(serialized, UserInteractionStepDTO.class);
        Step deserializedStep = deserialized.getBusinessObject();

        assertEquals("interaction title", deserialized.getInteractionTitle());
        assertEquals("interaction message", deserialized.getMessage());
        assertEquals(1, deserialized.getInteractionInputs().size());
        assertEquals("input-id", deserialized.getInteractionInputs().getFirst().getId());
        assertEquals("Input label", deserialized.getInteractionInputs().getFirst().getLabel());
        assertEquals("default value", ((SupportedTextInputDTO) deserialized.getInteractionInputs().getFirst())
                .getDefaultValue());
        assertEquals(step.getProperties().size(), deserializedStep.getProperties().size());
    }
}
