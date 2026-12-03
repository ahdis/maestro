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

package net.ihe.gazelle.maestro.transaction.step.business;

import net.ihe.gazelle.maestro.api.business.property.BooleanProperty;
import net.ihe.gazelle.maestro.api.business.property.StringListProperty;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.property.SupportedInputsProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.test.SupportedFileInput;
import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.api.business.userinteract.stub.GradingHandlerStub;
import net.ihe.gazelle.maestro.api.business.userinteract.stub.TransactionHandlerStub;
import net.ihe.gazelle.maestro.spi.business.StepRun;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionStepExecutorTest {

    @Test
    void grading_step_executor_test() {
        TransactionStepExecutor executor = new TransactionStepExecutor(new TransactionHandlerStub());
        StepRun stepRun = stepRun();

        StepRunReport report = executor.execute(stepRun);
        assertEquals(stepRun.getName(), report.getStepName());
        assertEquals(TransactionStepDefinition.TYPE, report.getType());
        assertEquals(StepResult.DONE, report.getResult());
    }

    private Step step() {
        return new Step()
                .setName("Transaction step")
                .setType(TransactionStepDefinition.TYPE)
                .setProperties(List.of(
                        new StringProperty(TransactionStepDefinition.FROM, "Sender"),
                        new StringProperty(TransactionStepDefinition.TO, "Receiver"),
                        new StringProperty(TransactionStepDefinition.TRANSACTION_ID, "ITI-103"),
                        new StringProperty(TransactionStepDefinition.OPERATION_ID, "push"),
                        new StringProperty(TransactionStepDefinition.REQUEST, "request"),
                        new StringProperty(TransactionStepDefinition.RESPONSE, "response"),
                        new SupportedInputsProperty(TransactionStepDefinition.TRANSACTION_INPUTS, List.of(
                                new SupportedFileInput()
                        )),
                        new BooleanProperty(TransactionStepDefinition.IS_SECURED, false)
                ));
    }

    private StepRun stepRun() {
        return new StepRun(step(), List.of());
    }
}
