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

package net.ihe.gazelle.maestro.interpreter.technical.structure;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.interpreter.business.structure.Test;
import net.ihe.gazelle.maestro.interpreter.technical.InstructionDTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.DTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;

import java.util.List;

@JsonTypeName("test")
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class TestDTO implements DTO<Test> {

    private final Test test;

    public TestDTO() {
        this(new Test());
    }

    public TestDTO(Test test) {
        this.test = test;
    }

    @JsonProperty("name")
    public String getName() {
        return test.getName();
    }

    public void setName(String name) {
        test.setName(name);
    }

    @SuppressWarnings("rawtypes")
    @JsonProperty("steps")
    public List<InstructionDTO> getSteps() {
        return test.getSteps().stream()
                .map(SubTypingDTO::fromBusinessObject)
                .map(InstructionDTO.class::cast)
                .toList();
    }

    @SuppressWarnings("rawtypes")
    public void setSteps(List<InstructionDTO> steps) {
        test.setSteps(
                steps.stream()
                        .map(InstructionDTO::getBusinessObject)
                        .toList()
        );
    }


    @Override
    public Test getBusinessObject() {
        return test;
    }
}
