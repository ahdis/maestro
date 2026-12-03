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

import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.userinteract.TransactionHandler;
import net.ihe.gazelle.maestro.spi.business.Handler;
import net.ihe.gazelle.maestro.spi.business.StepExecutor;
import net.ihe.gazelle.maestro.spi.technical.StepExecutorFactory;
import net.ihe.gazelle.maestro.transaction.step.business.TransactionStepDefinition;
import net.ihe.gazelle.maestro.transaction.step.business.TransactionStepExecutor;

import java.util.Map;
import java.util.Optional;

/**
 * Factory for creating TransactionExecutor instances.
 */
public class TransactionStepExecutorFactory implements StepExecutorFactory {

    /**
     * Default constructor.
     */
    public TransactionStepExecutorFactory() { /* Default constructor */ }

    @Override
    public String getSupportedStep() {
        return TransactionStepDefinition.TYPE;
    }

    @Override
    public Map<String, Class<? extends Handler>> getRequiredServices(Step step) {
        return Map.of(
                TransactionHandler.SERVICE_NAME, TransactionHandler.class
        );
    }

    @Override
    public StepExecutor createStepExecutor(Step step, Map<String, Handler> handlers) {
        return new TransactionStepExecutor(
                Optional.ofNullable((TransactionHandler) handlers.get(TransactionHandler.SERVICE_NAME))
                        .orElseThrow(() -> new IllegalArgumentException("No transaction handler provided"))
        );
    }
}
