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

import net.ihe.gazelle.maestro.api.business.manual.TransactionHandler;
import net.ihe.gazelle.maestro.api.business.message.TransactionCompleted;
import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.api.business.test.SupportedInput;
import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReportBuilder;
import net.ihe.gazelle.maestro.spi.business.StepExecutor;
import net.ihe.gazelle.maestro.spi.business.StepRun;

import java.util.List;

/**
 * Executor for user transaction steps.
 * This executor displays a transaction to users and waits for their acknowledgment.
 */
public class TransactionStepExecutor implements StepExecutor {

    private final TransactionHandler transactionHandler;

    /**
     * Creates a transaction step executor using the specified transaction handler.
     *
     * @param transactionHandler the handler used to display transaction steps and collect user acknowledgment
     */
    public TransactionStepExecutor(TransactionHandler transactionHandler) {
        this.transactionHandler = transactionHandler;
    }

    @Override
    public StepRunReport execute(StepRun stepRun) {
        TransactionCompleted transactionCompleted = transactionHandler.askTransaction(stepRun.getTimeout());
        List<SupportedInput> supportedInputs = List.of();
        if (stepRun.hasProperty(TransactionStepDefinition.TRANSACTION_INPUTS)) {
            supportedInputs = stepRun.getPropertyValue(TransactionStepDefinition.TRANSACTION_INPUTS);
        }
        TransactionCompletedValidator responseValidator = new TransactionCompletedValidator(supportedInputs);
        responseValidator.validate(transactionCompleted).orThrow(IllegalArgumentException::new);
        List<Property> inputs = transactionCompleted.getInputs();
        return buildStepRunReport(stepRun, inputs);
    }

    private StepRunReport buildStepRunReport(StepRun stepRun, List<Property> inputs) {
        return new StepRunReportBuilder()
                .setStepName(stepRun.getName())
                .setType(TransactionStepDefinition.TYPE)
                .setResult(StepResult.DONE)
                .setInputs(inputs.stream().map(Property::copy).toList())
                .setOutputs(inputs.stream()
                        .filter(input -> input.getValue() != null
                                && !(input.getValue() instanceof String text && text.isBlank()))
                        .map(Property::copy).toList())
                .build();
    }
}
