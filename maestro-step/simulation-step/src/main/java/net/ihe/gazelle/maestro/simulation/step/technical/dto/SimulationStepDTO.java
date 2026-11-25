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

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.technical.dto.test.StepDTO;
import net.ihe.gazelle.maestro.simulation.step.business.SimulationStepDefinition;

@JsonTypeName(SimulationStepDefinition.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class SimulationStepDTO extends StepDTO {

    public SimulationStepDTO() {
        super(new Step());
    }

    public SimulationStepDTO(Step step) {
        super(step);
    }

    @JsonProperty(SimulationStepDefinition.SIMULATION_SERVICE)
    public String getSimulationService() {
        return step.getPropertyValue(SimulationStepDefinition.SIMULATION_SERVICE);
    }

    public void setSimulationService(String validationService) {
        step.addProperty(
                new StringProperty(SimulationStepDefinition.SIMULATION_SERVICE, validationService)
        );
    }

    @JsonProperty(SimulationStepDefinition.SEQUENCE_ID)
    public String getSequenceId() {
        return step.getPropertyValue(SimulationStepDefinition.SEQUENCE_ID);
    }

    public void setSequenceId(String validationProfile) {
        step.addProperty(
                new StringProperty(SimulationStepDefinition.SEQUENCE_ID, validationProfile)
        );
    }
}
