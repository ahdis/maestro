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

package net.ihe.gazelle.maestro.interpreter.business.structure;

import net.ihe.gazelle.maestro.interpreter.business.Instruction;
import net.ihe.gazelle.maestro.interpreter.business.MaestroSession;

import java.util.Objects;

public class If implements Instruction {

    private Instruction condition;
    private Instruction then;
    private Instruction otherwise;

    @Override
    public Object execute(MaestroSession session) {
        if (Boolean.TRUE.equals(condition.execute(session))) {
            return then.execute(session);
        } else {
            if (otherwise != null) {
                return otherwise.execute(session);
            }
        }
        return null;
    }

    public Instruction getCondition() {
        return condition;
    }

    public If setCondition(Instruction condition) {
        this.condition = condition;
        return this;
    }

    public Instruction getThen() {
        return then;
    }

    public If setThen(Instruction then) {
        this.then = then;
        return this;
    }

    public Instruction getOtherwise() {
        return otherwise;
    }

    public If setOtherwise(Instruction otherwise) {
        this.otherwise = otherwise;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof If anIf)) return false;
        return Objects.equals(condition, anIf.condition)
                && Objects.equals(then, anIf.then)
                && Objects.equals(otherwise, anIf.otherwise);
    }

    @Override
    public int hashCode() {
        return Objects.hash(condition, then, otherwise);
    }
}
