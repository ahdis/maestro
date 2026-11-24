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
import net.ihe.gazelle.maestro.interpreter.business.steps.Grading;

import java.util.List;

@JsonTypeName(Grading.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class GradingDTO extends AbstractStepDTO<Grading> {

    public GradingDTO() {
        super(new Grading());
    }

    public GradingDTO(Grading grading) {
        super(grading);
    }

    @JsonProperty(value = "criteria")
    public List<String> getCriteria() {
        return instruction.getCriteria();
    }

    public void setCriteria(List<String> criteria) {
        instruction.setCriteria(criteria);
    }

    @Override
    public Class<Grading> getBusinessObjectClass() {
        return Grading.class;
    }
}
