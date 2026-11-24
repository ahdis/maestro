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

package net.ihe.gazelle.maestro.interpreter.business.condition;

import net.ihe.gazelle.maestro.interpreter.business.Instruction;
import net.ihe.gazelle.maestro.interpreter.business.MaestroSession;

import java.util.Objects;

public class InputDefined implements Instruction {

    private String inputName;

    @Override
    public Object execute(MaestroSession session) {
        return resolveReference(session, inputName) != null;
    }

    public String getInputName() {
        return inputName;
    }

    public InputDefined setInputName(String inputName) {
        this.inputName = inputName;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof InputDefined that)) return false;
        return Objects.equals(inputName, that.inputName);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(inputName);
    }
}
