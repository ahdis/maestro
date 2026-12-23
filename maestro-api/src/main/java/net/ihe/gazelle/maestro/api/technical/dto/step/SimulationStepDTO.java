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

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(
        name = "SimulationStep",
        description = "A Simulation Step is an automated step that executes a simulation sequence on a specified simulation service."
)
@JsonTypeName(SimulationStepDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class SimulationStepDTO extends StepDTO {

    public static final String TYPE = "SIMULATION";
    private static final String SIMULATION_SERVICE = "simulationService";
    private static final String SEQUENCE_ID = "sequenceId";

    public SimulationStepDTO() {
        super(new Step().setType(TYPE));
    }

    @JsonCreator
    public SimulationStepDTO(
            @JsonProperty(value = SIMULATION_SERVICE, required = true)
            String simulationService,
            @JsonProperty(value = SEQUENCE_ID, required = true)
            String sequenceId
    ) {
        this();
        setSimulationService(simulationService);
        setSequenceId(sequenceId);
    }

    public SimulationStepDTO(Step step) {
        super(step);
    }

    @Override
    public List<String> additionalPropertiesToIgnore() {
        return List.of(SIMULATION_SERVICE, SEQUENCE_ID);
    }

    @Schema(
            name = SIMULATION_SERVICE,
            description = "The name of the simulation service that execute the simulation sequence."
    )
    @JsonProperty(SIMULATION_SERVICE)
    public String getSimulationService() {
        return step.getPropertyValue(SIMULATION_SERVICE);
    }

    public void setSimulationService(String simulationService) {
        step.addProperty(
                new StringProperty(SIMULATION_SERVICE, simulationService)
        );
    }

    @Schema(
            name = SEQUENCE_ID,
            description = "The name of the simulation sequence to execute."
    )
    @JsonProperty(SEQUENCE_ID)
    public String getSequenceId() {
        return step.getPropertyValue(SEQUENCE_ID);
    }

    public void setSequenceId(String sequenceId) {
        step.addProperty(
                new StringProperty(SEQUENCE_ID, sequenceId)
        );
    }
}
