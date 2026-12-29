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

package net.ihe.gazelle.maestro.simulation.step.technical.mock;

import net.ihe.gazelle.simulation.business.callback.SimulationReport;
import net.ihe.gazelle.simulation.business.sequence.SimulationSequence;
import net.ihe.gazelle.simulation.business.setup.AdditionalInstructions;
import net.ihe.gazelle.simulation.business.setup.SimulationRequest;
import net.ihe.gazelle.simulation.client.business.SimulationClient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SimulationClientMock implements SimulationClient {

    private final List<SimulationRequest> requests = new ArrayList<>();
    private List<SimulationSequence> sequences = List.of();
    private AdditionalInstructions instructions;
    private SimulationReport report;
    private RuntimeException failure;

    public void setSequences(List<SimulationSequence> sequences) {
        this.sequences = sequences;
    }

    public void setInstructions(AdditionalInstructions instructions) {
        this.instructions = instructions;
    }

    public void setReport(SimulationReport report) {
        this.report = report;
    }

    public void setFailure(RuntimeException failure) {
        this.failure = failure;
    }

    public List<SimulationRequest> getRequests() {
        return List.copyOf(requests);
    }

    @Override
    public void simulate(SimulationRequest request, Consumer<AdditionalInstructions> instructionHandler,
                         Consumer<SimulationReport> reportConsumer) {
        requests.add(request);
        if (failure != null) {
            throw failure;
        }
        if (instructions != null) {
            instructionHandler.accept(instructions);
        }
        if (report != null) {
            reportConsumer.accept(report);
        }
    }

    @Override
    public String getChecksum(List<SimulationSequence> simulationSequences) {
        return "";
    }

    @Override
    public List<SimulationSequence> getSimulationSequences() {
        return sequences;
    }
}
