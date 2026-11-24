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
import net.ihe.gazelle.maestro.interpreter.business.structure.If;
import net.ihe.gazelle.maestro.interpreter.technical.InstructionDTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;

@JsonTypeName("if")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IfDTO extends InstructionDTO<If> {

    public IfDTO() {
        super(new If());
    }

    public IfDTO(If ifInstruction) {
        super(ifInstruction);
    }

    @SuppressWarnings("java:S1452")
    @JsonProperty("condition")
    public InstructionDTO<?> getCondition() {
        return (InstructionDTO<?>) SubTypingDTO.fromBusinessObject(instruction.getCondition());
    }

    @JsonProperty("condition")
    public void setCondition(InstructionDTO<?> condition) {
        instruction.setCondition(condition.getBusinessObject());
    }

    @SuppressWarnings("java:S1452")
    @JsonProperty("then")
    public InstructionDTO<?> getThen() {
        return (InstructionDTO<?>) SubTypingDTO.fromBusinessObject(instruction.getThen());
    }

    @JsonProperty("then")
    public void setThen(InstructionDTO<?>  then) {
        instruction.setThen(then.getBusinessObject());
    }

    @SuppressWarnings("java:S1452")
    @JsonProperty("otherwise")
    public InstructionDTO<?> getOtherwise() {
        return (InstructionDTO<?>) SubTypingDTO.fromBusinessObject(instruction.getOtherwise());
    }

    @JsonProperty("otherwise")
    public void setOtherwise(InstructionDTO<?> otherwise) {
        instruction.setOtherwise(otherwise.getBusinessObject());
    }

    @Override
    public Class<If> getBusinessObjectClass() {
        return If.class;
    }
}
