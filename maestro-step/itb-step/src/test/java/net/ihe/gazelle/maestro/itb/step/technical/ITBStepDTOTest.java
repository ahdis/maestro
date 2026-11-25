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

package net.ihe.gazelle.maestro.itb.step.technical;

import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.itb.step.business.ItbStepDefinition;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import net.ihe.gazelle.modelmarshaller.technical.serialization.TextSerDes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ITBStepDTOTest {

    private static final TextSerDes SER_DES = new JacksonSerDes();

    @Test
    void shouldSerializeAndDeserializeITBStep() {
        ITBStepDTO original = new ITBStepDTO(new Step()
                .setType(ItbStepDefinition.TYPE));
        original.setTestCase("test-case");
        original.setActorId("actor-id");
        original.setExecutionMode("execution-mode");
        original.setItbPayloadMode("payload-mode");
        Step step = original.getBusinessObject();

        String serialized = SER_DES.serializeAsString(original);
        ITBStepDTO deserialized = SER_DES.deserialize(serialized, ITBStepDTO.class);
        Step deserializedStep = deserialized.getBusinessObject();

        assertEquals("test-case", deserialized.getTestCase());
        assertEquals("actor-id", deserialized.getActorId());
        assertEquals("execution-mode", deserialized.getExecutionMode());
        assertEquals("payload-mode", deserialized.getItbPayloadMode());
        assertEquals(step.getProperties().size(), deserializedStep.getProperties().size());
    }
}
