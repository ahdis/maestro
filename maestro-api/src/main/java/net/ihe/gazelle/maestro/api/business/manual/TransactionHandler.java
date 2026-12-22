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

package net.ihe.gazelle.maestro.api.business.manual;

import net.ihe.gazelle.lang.ExecutionRuntimeException;
import net.ihe.gazelle.lang.InterruptedRuntimeException;
import net.ihe.gazelle.lang.TimeoutRuntimeException;
import net.ihe.gazelle.maestro.api.business.message.TransactionCompleted;
import net.ihe.gazelle.maestro.spi.business.Handler;

/**
 * The transaction handler is used to ask transaction to be performed manually.
 */
public interface TransactionHandler extends Handler {

    /**
     * The name of the service associated with transaction
     */
    String SERVICE_NAME = "Transaction Service";

    /**
     * The name of the interface of the transaction
     */
    String INTERFACE_NAME = "Transaction API";

    /**
     * Displays a message during the grading process.
     *
     * @param timeout the timeout for the grading process
     * @return an instance of {@code GradingCompleted} representing the result of the grading
     * @throws TimeoutRuntimeException if the future does not complete before the timeout expires
     * @throws ExecutionRuntimeException if the future completes exceptionally
     * @throws InterruptedRuntimeException if the waiting thread is interrupted
     */
    TransactionCompleted askTransaction(long timeout);
}
