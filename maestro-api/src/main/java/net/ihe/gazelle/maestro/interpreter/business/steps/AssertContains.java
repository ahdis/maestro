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

package net.ihe.gazelle.maestro.interpreter.business.steps;

import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.interpreter.business.MaestroSession;

import java.util.Objects;

public class AssertContains extends Step {

    public static final String TYPE = "ASSERT_CONTAINS";

    private String expected;
    private String actual;

    @Override
    public StepRunReport execute(MaestroSession session) {
        session.onStepRunStarted(name + " " + TYPE);
        Object object = resolveReference(session, actual);
        if (!(object instanceof String actualValue)) {
            throw new IllegalStateException("Actual value " + actual + " does not reference a String");
        }
        StepRunReport report = new StepRunReport()
                .setType(TYPE)
                .setStepName(name);
        StepResult result = StepResult.FAILED;

        if (actualValue.contains(expected)) {
            result = StepResult.PASSED;
        }
        report.setResult(result);
        session.onStepRunFinished(name + " " + TYPE + " " + result);
        return report;
    }

    public String getExpected() {
        return expected;
    }

    public AssertContains setExpected(String expected) {
        this.expected = expected;
        return this;
    }

    public String getActual() {
        return actual;
    }

    public AssertContains setActual(String actual) {
        this.actual = actual;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof AssertContains that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(expected, that.expected)
                && Objects.equals(actual, that.actual);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), expected, actual);
    }
}
