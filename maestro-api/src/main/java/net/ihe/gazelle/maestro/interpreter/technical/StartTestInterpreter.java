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

package net.ihe.gazelle.maestro.interpreter.technical;

import com.fasterxml.jackson.annotation.*;
import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.api.technical.dto.message.MessageDTO;
import net.ihe.gazelle.maestro.api.technical.dto.property.PropertyDTO;
import net.ihe.gazelle.maestro.interpreter.business.TestRun;
import net.ihe.gazelle.maestro.interpreter.technical.structure.TestDTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.DTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;

import java.util.List;

@JsonTypeName(StartTestInterpreter.TYPE)
public class StartTestInterpreter extends MessageDTO<TestRun> {

    @JsonIgnore
    public static final String TYPE = "START_INTERPRETER";

    public StartTestInterpreter() {
        super(new TestRun());
    }

    public StartTestInterpreter(TestRun message) {
        super(message);
    }

    @SuppressWarnings("rawtypes")
    @JsonProperty("inputs")
    public List<PropertyDTO> getInputs() {
        return message.getInputs().stream()
                .map(SubTypingDTO::fromBusinessObject)
                .map(PropertyDTO.class::cast)
                .toList();
    }

    public void setInputs(List<PropertyDTO<?>> inputs) {
        message.setInputs(
                inputs.stream()
                        .map(DTO::getBusinessObject)
                        .map(Property.class::cast)
                        .toList()
        );
    }

    public TestDTO getTest() {
        return new TestDTO(message.getTest());
    }

    public void setTest(TestDTO test) {
        message.setTest(test.getBusinessObject());
    }

    @Override
    public Class<TestRun> getBusinessObjectClass() {
        return TestRun.class;
    }
}
