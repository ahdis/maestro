/*
 * Copyright 2025-2026 IHE International.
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

package net.ihe.gazelle.maestro.engine.business.stub;

import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReportBuilder;
import net.ihe.gazelle.maestro.spi.business.StepExecutor;
import net.ihe.gazelle.maestro.spi.business.StepRun;

import java.util.concurrent.TimeUnit;

import static net.ihe.gazelle.maestro.api.business.testreport.StepResult.DONE;
import static net.ihe.gazelle.maestro.api.business.testreport.StepResult.PASSED;
import static org.awaitility.Awaitility.await;

public class Instrumented4TestStepExecutor implements StepExecutor {

    @Override
    public StepRunReport execute(StepRun stepRun) {
        try {
            if (stepRun.getName().contains("timeout")) {
                await().during(10, TimeUnit.MILLISECONDS);
            }
            if (stepRun.getName().contains("skip")) {
                await().during(100, TimeUnit.MILLISECONDS);
            }
            stepRun.getPropertyValue(Instrumented4TestStepDefinition.REQUIRED_INPUT);

            StepResult result = PASSED;
            if ("done".equals(stepRun.getName())) {
                result = DONE;
            }

            StepRunReportBuilder reportBuilder = new StepRunReportBuilder()
                    .setStepName(stepRun.getName())
                    .setType(stepRun.getType())
                    .setResult(result);

            return reportBuilder.build();
        } catch (Exception _) {
            return null;
        }
    }
}
