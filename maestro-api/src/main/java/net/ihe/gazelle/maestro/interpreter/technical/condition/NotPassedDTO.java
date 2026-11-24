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

package net.ihe.gazelle.maestro.interpreter.technical.condition;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.annotation.JsonValue;
import net.ihe.gazelle.maestro.interpreter.business.condition.NotPassed;
import net.ihe.gazelle.maestro.interpreter.technical.InstructionDTO;

@JsonTypeName("notPassed")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotPassedDTO extends InstructionDTO<NotPassed> {

    public NotPassedDTO() {
        super(new NotPassed());
    }

    public NotPassedDTO(NotPassed notPassed) {
        super(notPassed);
    }

    @JsonCreator
    public NotPassedDTO(String reference) {
        super(new NotPassed().setStepReference(reference));
    }

    @JsonValue
    public String getReference() {
        return instruction.getStepReference();
    }

    @Override
    public Class<NotPassed> getBusinessObjectClass() {
        return NotPassed.class;
    }
}
