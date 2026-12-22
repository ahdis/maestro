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

package net.ihe.gazelle.maestro.engine.technical.manual;

import net.ihe.gazelle.maestro.api.business.MaestroObserver;
import net.ihe.gazelle.maestro.api.business.manual.TransactionHandler;
import net.ihe.gazelle.maestro.api.business.message.AskTransaction;
import net.ihe.gazelle.maestro.api.business.message.TransactionCompleted;

import java.util.concurrent.CompletableFuture;

/**
 * Implementation of {@link TransactionHandler} that delegates transaction
 * events to a {@link MaestroObserver}.
 */
public class TransactionHandlerImpl extends ManualStepHandler<TransactionCompleted> implements TransactionHandler {

    /**
     * Creates a new {@code TransactionHandlerImpl} using the specified observer.
     *
     * @param observer the {@link MaestroObserver} that will receive user interaction events
     */
    public TransactionHandlerImpl(MaestroObserver observer) {
        super(observer);
    }

    @Override
    public TransactionCompleted askTransaction(long timeout) {
        CompletableFuture<TransactionCompleted> future = observer.askTransaction(
                new AskTransaction()
        );

        return await(timeout, future,
                "Timeout while waiting for transaction",
                "Interrupted while waiting for transaction");
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
