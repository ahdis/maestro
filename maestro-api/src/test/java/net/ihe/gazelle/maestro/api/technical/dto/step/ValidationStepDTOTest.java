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

package net.ihe.gazelle.maestro.api.technical.dto.step;

import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import net.ihe.gazelle.modelmarshaller.technical.serialization.TextSerDes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ValidationStepDTOTest {

    private static final TextSerDes SER_DES = new JacksonSerDes();

    @Test
    void shouldSerializeAndDeserializeValidationStep() {
        ValidationStepDTO original = new ValidationStepDTO(
                "validation-service",
                "validation-profile",
                "content to validate"
        );
        Step step = original.getBusinessObject();

        String serialized = SER_DES.serializeAsString(original);
        ValidationStepDTO deserialized = SER_DES.deserialize(serialized, ValidationStepDTO.class);
        Step deserializedStep = deserialized.getBusinessObject();

        assertEquals("validation-service", deserializedStep.getPropertyValue(ValidationStepDTO.VALIDATION_SERVICE));
        assertEquals("validation-profile", deserializedStep.getPropertyValue(ValidationStepDTO.VALIDATION_PROFILE));
        assertEquals("content to validate", deserializedStep.getPropertyValue(ValidationStepDTO.CONTENT_TO_VALIDATE));
        assertEquals(step.getProperties().size(), deserializedStep.getProperties().size());
    }

    @Test
    void shouldSerializeAndDeserializeNullOptionalFieldValidationStep() {
        ValidationStepDTO original = new ValidationStepDTO(
                "validation-service",
                "validation-profile",
                null
        );
        Step step = original.getBusinessObject();

        String serialized = SER_DES.serializeAsString(original);
        ValidationStepDTO deserialized = SER_DES.deserialize(serialized, ValidationStepDTO.class);
        Step deserializedStep = deserialized.getBusinessObject();

        assertEquals("validation-service", deserializedStep.getPropertyValue(ValidationStepDTO.VALIDATION_SERVICE));
        assertEquals("validation-profile", deserializedStep.getPropertyValue(ValidationStepDTO.VALIDATION_PROFILE));
        assertNull(deserializedStep.getOptionalPropertyValue(ValidationStepDTO.CONTENT_TO_VALIDATE));
        assertEquals(step.getProperties().size(), deserializedStep.getProperties().size());
    }
}
