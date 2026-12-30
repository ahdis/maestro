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

package net.ihe.gazelle.maestro.api.business.testreport;

import net.ihe.gazelle.maestro.api.business.grading.GradingStepDefinition;
import net.ihe.gazelle.maestro.api.business.test.GradingMethod;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TestReportResultComputationTest {

    @Test
    void automatedRunUsesMostSevereStepResult() {
        assertEquals(Result.FAILED, run(GradingMethod.AUTOMATED,
                StepResult.PASSED, StepResult.FAILED).computeResult());
        assertEquals(Result.INCONCLUSIVE, run(GradingMethod.AUTOMATED,
                StepResult.PASSED, StepResult.FAILED, StepResult.INCONCLUSIVE).computeResult());
        assertEquals(Result.PASSED, run(GradingMethod.AUTOMATED,
                StepResult.DONE, StepResult.SKIPPED, StepResult.PASSED).computeResult());
        assertEquals(Result.INCONCLUSIVE, run(GradingMethod.AUTOMATED,
                StepResult.DONE, StepResult.SKIPPED).computeResult());
    }

    @Test
    void monitoredRunUsesFinalStepResult() {
        assertEquals(Result.PASSED, run(GradingMethod.MONITORED,
                StepResult.FAILED, StepResult.PASSED).computeResult());
        assertEquals(Result.PASSED_WITH_WARNINGS, run(GradingMethod.MONITORED,
                StepResult.PASSED, StepResult.PASSED_WITH_WARNINGS).computeResult());
        assertEquals(Result.FAILED, run(GradingMethod.MONITORED,
                StepResult.PASSED, StepResult.FAILED).computeResult());
        assertEquals(Result.INCONCLUSIVE, run(GradingMethod.MONITORED,
                StepResult.PASSED, StepResult.INCONCLUSIVE).computeResult());
    }

    @Test
    void selfAssessedRunUsesFinalStepResult() {
        assertEquals(Result.FAILED, run(GradingMethod.SELF_ASSESSED,
                StepResult.PASSED, StepResult.FAILED).computeResult());
        assertEquals(Result.PASSED_WITH_WARNINGS, run(GradingMethod.SELF_ASSESSED,
                StepResult.PASSED, StepResult.PASSED_WITH_WARNINGS).computeResult());
        assertEquals(Result.PASSED, run(GradingMethod.SELF_ASSESSED,
                StepResult.FAILED, StepResult.PASSED).computeResult());
        assertEquals(Result.INCONCLUSIVE, run(GradingMethod.SELF_ASSESSED,
                StepResult.FAILED, StepResult.DONE).computeResult());
    }

    @Test
    void reportUsesComputedRunAndSubreportResults() {
        TestReport report = new TestReport()
                .addTestRunReport(run(GradingMethod.AUTOMATED, StepResult.PASSED))
                .addTestRunReport(run(GradingMethod.AUTOMATED, StepResult.FAILED));
        assertEquals(Result.FAILED, report.computeResult());

        TestReport withUndefinedRun = new TestReport()
                .addTestRunReport(run(GradingMethod.AUTOMATED,
                        StepResult.PASSED, StepResult.FAILED, StepResult.INCONCLUSIVE));
        assertEquals(Result.INCONCLUSIVE, withUndefinedRun.computeResult());

        TestReport subReport = new TestReport().setResult(Result.FAILED);
        TestReport parent = new TestReport()
                .addTestRunReport(run(GradingMethod.AUTOMATED, StepResult.PASSED))
                .addSubReport(subReport);
        assertEquals(Result.FAILED, parent.computeResult());
    }

    private TestRunReport run(GradingMethod gradingMethod, StepResult... results) {
        net.ihe.gazelle.maestro.api.business.testreport.Test test = new net.ihe.gazelle.maestro.api.business.testreport.Test("test").setGradingMethod(gradingMethod);
        TestRunReport report = new TestRunReport().setTest(test);
        for (StepResult stepResult : results) {
            if (GradingMethod.AUTOMATED.equals(gradingMethod)) {
                report.addStepRunReport(new StepRunReport("STEP", stepResult));
            } else {
                report.addStepRunReport(new StepRunReport(GradingStepDefinition.TYPE, stepResult));
            }
        }
        report.computeResult();
        return report;
    }
}
