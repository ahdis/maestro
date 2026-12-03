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

package net.ihe.gazelle.maestro.transaction.step.technical;

import net.ihe.gazelle.maestro.api.business.property.BooleanProperty;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.property.SupportedInputsProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.test.SupportedFileInput;
import net.ihe.gazelle.maestro.api.business.userinteract.TransactionHandler;
import net.ihe.gazelle.maestro.api.business.userinteract.UserInteractionHandler;
import net.ihe.gazelle.maestro.api.business.userinteract.stub.TransactionHandlerStub;
import net.ihe.gazelle.maestro.api.business.userinteract.stub.UserInteractionHandlerStub;
import net.ihe.gazelle.maestro.spi.business.Handler;
import net.ihe.gazelle.maestro.spi.business.StepExecutor;
import net.ihe.gazelle.maestro.transaction.step.business.TransactionStepDefinition;
import net.ihe.gazelle.maestro.transaction.step.business.TransactionStepExecutor;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionStepExecutorFactoryTest {

    private final TransactionStepExecutorFactory factory = new TransactionStepExecutorFactory();

    @Test
    void stepTypeTest() {
        assertEquals(TransactionStepDefinition.TYPE, factory.getSupportedStep());
    }

    @Test
    void getRequiredServicesOfUserInteractionStep() {
        Step transactionStep = getTransactionStep();
        assertEquals(1, factory.getRequiredServices(transactionStep).size());
    }

    @Test
    void createStepExecutorTest() {
        Step transactionStep = getTransactionStep();
        TransactionHandler handler = new TransactionHandlerStub();
        Map<String, Handler> emptyHandlers = Map.of();
        assertThrows(IllegalArgumentException.class, () -> factory.createStepExecutor(transactionStep, emptyHandlers));

        StepExecutor executor = factory.createStepExecutor(transactionStep, Map.of(
                TransactionHandler.SERVICE_NAME,
                handler)
        );

        assertInstanceOf(TransactionStepExecutor.class, executor);
    }

    private Step getTransactionStep() {
        return new Step()
                .setName("transactionStep")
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
}
