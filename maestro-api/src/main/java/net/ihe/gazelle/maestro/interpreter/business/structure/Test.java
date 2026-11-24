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

import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.api.business.testreport.TestBuilder;
import net.ihe.gazelle.maestro.api.business.testreport.TestRunReport;
import net.ihe.gazelle.maestro.api.business.testreport.TestRunReportBuilder;
import net.ihe.gazelle.maestro.interpreter.business.Instruction;
import net.ihe.gazelle.maestro.interpreter.business.MaestroSession;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Test implements Instruction {

    private String name;
    private List<Instruction> steps = new ArrayList<>();

    @Override
    public TestRunReport execute(MaestroSession session) {
        session.onTestRunStarted(name);
        TestRunReportBuilder builder = new TestRunReportBuilder()
                .setTest(new TestBuilder().setId(name));
        for (Instruction expression : steps) {
            Object result = expression.execute(session);
            if (result instanceof StepRunReport stepRunReport) {
                builder.addStepRunReport(stepRunReport);
            }
        }
        TestRunReport report = builder.build();
        session.onTestRunFinished(name + " with result " + report.getResult());
        return report;
    }

    public String getName() {
        return name;
    }

    public Test setName(String name) {
        this.name = name;
        return this;
    }

    public List<Instruction> getSteps() {
        return steps;
    }

    public Test setSteps(List<Instruction> steps) {
        this.steps = steps;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Test test)) return false;
        return Objects.equals(name, test.name)
                && Objects.equals(steps, test.steps);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, steps);
    }
}
