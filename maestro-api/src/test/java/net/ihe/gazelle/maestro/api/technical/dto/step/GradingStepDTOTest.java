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

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GradingStepDTOTest {

    private static final TextSerDes SER_DES = new JacksonSerDes();

    @Test
    void shouldSerializeAndDeserializeGradingStep() {
        GradingStepDTO original = new GradingStepDTO(new Step()
                .setType(GradingStepDTO.TYPE));
        original.setCriteria(List.of("grading criteria"));
        Step step = original.getBusinessObject();

        String serialized = SER_DES.serializeAsString(original);
        GradingStepDTO deserialized = SER_DES.deserialize(serialized, GradingStepDTO.class);
        Step deserializedStep = deserialized.getBusinessObject();

        assertEquals(List.of("grading criteria"), deserialized.getCriteria());
        assertEquals(step.getProperties().size(), deserializedStep.getProperties().size());
    }
}
