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

package net.ihe.gazelle.maestro.simulation.step.technical.dto;

import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.simulation.step.business.SimulationStepDefinition;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import net.ihe.gazelle.modelmarshaller.technical.serialization.TextSerDes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SimulationStepDTOTest {

    private static final TextSerDes SER_DES = new JacksonSerDes();

    @Test
    void shouldSerializeAndDeserializeSimulationStep() {
        SimulationStepDTO original = new SimulationStepDTO(new Step()
                .setType(SimulationStepDefinition.TYPE));
        original.setSimulationService("simulation-service");
        original.setSequenceId("sequence-id");

        String serialized = SER_DES.serializeAsString(original);
        SimulationStepDTO deserialized = SER_DES.deserialize(serialized, SimulationStepDTO.class);

        assertEquals("simulation-service", deserialized.getSimulationService());
        assertEquals("sequence-id", deserialized.getSequenceId());
    }
}
