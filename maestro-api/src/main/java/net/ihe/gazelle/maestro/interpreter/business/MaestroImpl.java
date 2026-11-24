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

package net.ihe.gazelle.maestro.interpreter.business;

import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.api.business.testreport.TestReport;
import net.ihe.gazelle.maestro.api.business.testreport.TestReportBuilder;
import net.ihe.gazelle.maestro.api.business.testreport.TestRunReport;

import java.util.concurrent.Executors;

public class MaestroImpl implements Maestro {

    @Override
    public void executeTest(TestRun testRun, MaestroSession session) {
        for (Property property : testRun.getInputs()) {
            session.setVariable(property.getName(), property.getValue());
        }
        try {
            Executors.newSingleThreadExecutor().execute(
                    () -> {
                        TestRunReport testRunReport = testRun.getTest().execute(session);
                        TestReport report = new TestReportBuilder()
                                .addTestRunReport(testRunReport)
                                .build();
                        session.onExecutionFinished("Execution finished with result : " + report.getResult());
                    }
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
