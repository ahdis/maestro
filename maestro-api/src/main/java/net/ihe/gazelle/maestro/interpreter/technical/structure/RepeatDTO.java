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
import net.ihe.gazelle.maestro.interpreter.business.structure.Repeat;
import net.ihe.gazelle.maestro.interpreter.technical.InstructionDTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;

import java.util.List;

@JsonTypeName("repeat")
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class RepeatDTO extends InstructionDTO<Repeat> {

    public RepeatDTO() {
        super(new Repeat());
    }

    public RepeatDTO(Repeat repeat) {
        super(repeat);
    }

    @SuppressWarnings("rawtypes")
    @JsonProperty("steps")
    public List<InstructionDTO> getSteps() {
        return instruction.getSteps().stream()
                .map(SubTypingDTO::fromBusinessObject)
                .map(InstructionDTO.class::cast)
                .toList();
    }

    @SuppressWarnings("rawtypes")
    public void setSteps(List<InstructionDTO> steps) {
        instruction.setSteps(
                steps.stream()
                        .map(InstructionDTO::getBusinessObject)
                        .toList()
        );
    }

    @SuppressWarnings("java:S1452")
    @JsonProperty("while")
    public InstructionDTO<?> getWhileClause() {
        return (InstructionDTO<?>) SubTypingDTO.fromBusinessObject(instruction.getWhileClause());
    }

    public void setWhileClause(InstructionDTO<?> whileClause) {
        instruction.setWhileClause(whileClause.getBusinessObject());
    }

    @Override
    public Class<Repeat> getBusinessObjectClass() {
        return Repeat.class;
    }
}
