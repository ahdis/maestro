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

package net.ihe.gazelle.maestro.interpreter.technical.step;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.interpreter.business.steps.ITB;

@JsonTypeName(ITB.TYPE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ITBDTO extends AbstractStepDTO<ITB> {

    public ITBDTO() {
        super(new ITB());
    }

    public ITBDTO(ITB instruction) {
        super(instruction);
    }

    @JsonProperty(value = "testCase")
    public String getTestCase() {
        return instruction.getTestCase();
    }

    public void setTestCase(String testCase) {
        instruction.setTestCase(testCase);
    }

    @JsonProperty("systemID")
    public String getSystemID() {
        return instruction.getSystemID();
    }

    public void setSystemID(String systemID) {
        instruction.setSystemID(systemID);
    }

    @JsonProperty("actorID")
    public String getActorID() {
        return instruction.getActorID();
    }

    public void setActorID(String actorID) {
        instruction.setActorID(actorID);
    }

    @JsonProperty("executionMode")
    public String getExecutionMode() {
        return instruction.getExecutionMode();
    }

    public void setExecutionMode(String executionMode) {
        instruction.setExecutionMode(executionMode);
    }

    @Override
    public Class<ITB> getBusinessObjectClass() {
        return ITB.class;
    }
}
