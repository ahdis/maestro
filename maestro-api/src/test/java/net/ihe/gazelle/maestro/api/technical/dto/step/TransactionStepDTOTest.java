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
import net.ihe.gazelle.maestro.api.technical.dto.test.SupportedTextInputDTO;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import net.ihe.gazelle.modelmarshaller.technical.serialization.TextSerDes;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class TransactionStepDTOTest {

    private static final TextSerDes SER_DES = new JacksonSerDes();

    @Test
    void shouldSerializeAndDeserializeTransactionStep() {
        TransactionStepDTO original = new TransactionStepDTO(new Step()
                .setType(TransactionStepDTO.TYPE));
        original.setFrom("from");
        original.setTo("to");
        original.setTransactionId("transactionId");
        original.setOperationId("operationId");
        original.setRequest("request");
        original.setResponse("response");
        original.setTransactionInputs(List.of(new SupportedTextInputDTO()));
        original.setIsSecured(false);
        Step step = original.getBusinessObject();

        String serialized = SER_DES.serializeAsString(original);
        TransactionStepDTO deserialized = SER_DES.deserialize(serialized, TransactionStepDTO.class);
        Step deserializedStep = deserialized.getBusinessObject();

        assertEquals(step.getProperties().size(), deserializedStep.getProperties().size());
        assertEquals("from", deserialized.getFrom());
        assertEquals("to", deserialized.getTo());
        assertEquals("transactionId", deserialized.getTransactionId());
        assertEquals("operationId", deserialized.getOperationId());
        assertEquals("request", deserialized.getRequest());
        assertEquals("response", deserialized.getResponse());
        assertEquals(1, deserialized.getTransactionInputs().size());
        assertFalse(deserialized.getIsSecured());
    }
}
