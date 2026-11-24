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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Repeat implements Instruction {

    private List<Instruction> steps = new ArrayList<>();
    private Instruction whileClause;

    @Override
    public Object execute(MaestroSession session) {
        Object result = null;

        do {
            for (Instruction expression : steps) {
                result = expression.execute(session);
            }
        } while(Boolean.TRUE.equals(whileClause.execute(session)));

        return result;
    }

    public List<Instruction> getSteps() {
        return steps;
    }

    public Repeat setSteps(List<Instruction> steps) {
        this.steps = steps;
        return this;
    }

    public Instruction getWhileClause() {
        return whileClause;
    }

    public Repeat setWhileClause(Instruction whileClause) {
        this.whileClause = whileClause;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Repeat repeat)) return false;
        return Objects.equals(steps, repeat.steps)
                && Objects.equals(whileClause, repeat.whileClause);
    }

    @Override
    public int hashCode() {
        return Objects.hash(steps, whileClause);
    }
}
