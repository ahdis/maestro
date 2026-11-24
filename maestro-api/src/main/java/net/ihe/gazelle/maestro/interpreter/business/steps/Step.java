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

package net.ihe.gazelle.maestro.interpreter.business.steps;

import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.interpreter.business.Instruction;

import java.util.*;

public abstract class Step implements Instruction {

    protected String name;
    protected String description;
    protected boolean acceptUnsolicitedEvidence = false;
    protected List<Property> additionalProperties = new ArrayList<>();
    protected Map<String, String> outputMappings = new LinkedHashMap<>();

    public String getName() {
        return name;
    }

    public Step setName(String name) {
        this.name = name;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public Step setDescription(String description) {
        this.description = description;
        return this;
    }

    public Boolean getAcceptUnsolicitedEvidence() {
        return acceptUnsolicitedEvidence;
    }

    public Step setAcceptUnsolicitedEvidence(Boolean acceptUnsolicitedEvidence) {
        this.acceptUnsolicitedEvidence = acceptUnsolicitedEvidence;
        return this;
    }

    public List<Property> getAdditionalProperties() {
        return additionalProperties;
    }

    public Step setAdditionalProperties(List<Property> additionalProperties) {
        this.additionalProperties = additionalProperties;
        return this;
    }

    public Map<String, String> getOutputMappings() {
        return outputMappings;
    }

    public Step setOutputMappings(Map<String, String> outputMappings) {
        this.outputMappings = outputMappings;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Step step)) return false;
        return Objects.equals(name, step.name)
                && Objects.equals(description, step.description)
                && Objects.equals(acceptUnsolicitedEvidence, step.acceptUnsolicitedEvidence)
                && Objects.equals(additionalProperties, step.additionalProperties)
                && Objects.equals(outputMappings, step.outputMappings);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, acceptUnsolicitedEvidence, additionalProperties, outputMappings);
    }
}
