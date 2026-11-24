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
import net.ihe.gazelle.maestro.interpreter.business.steps.AssertContains;

@JsonTypeName(AssertContains.TYPE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssertContainsDTO extends AbstractStepDTO<AssertContains> {

    public AssertContainsDTO() {
        super(new AssertContains());
    }

    public AssertContainsDTO(AssertContains assertContains) {
        super(assertContains);
    }

    @JsonProperty(value = "expected")
    public String getExpected() {
        return instruction.getExpected();
    }

    public void setExpected(String expected) {
        instruction.setExpected(expected);
    }

    @JsonProperty(value = "actual")
    public String getActual() {
        return instruction.getActual();
    }

    public void setActual(String actual) {
        instruction.setActual(actual);
    }

    @Override
    public Class<AssertContains> getBusinessObjectClass() {
        return AssertContains.class;
    }
}
