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

import net.ihe.gazelle.lang.ExecutionRuntimeException;
import net.ihe.gazelle.lang.InterruptedRuntimeException;
import net.ihe.gazelle.lang.TimeoutRuntimeException;
import net.ihe.gazelle.maestro.api.business.MaestroObserver;
import net.ihe.gazelle.maestro.api.business.message.Message;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Base class for handlers that perform manual Maestro steps and wait for an
 * asynchronous completion message.
 *
 * @param <M> the type of completion message returned by the handled manual step
 */
public class ManualStepHandler<M extends Message> {

    /**
     * Observer used to delegate manual step requests and receive asynchronous completion messages.
     */
    protected final MaestroObserver observer;

    /**
     * Creates a manual step handler using the specified Maestro observer.
     *
     * @param observer the observer used to delegate manual step requests and receive asynchronous completion messages
     */
    protected ManualStepHandler(MaestroObserver observer) {
        this.observer = observer;
    }

    /**
     * Waits for the specified completion future to complete within the given timeout.
     *
     * @param timeout the maximum time to wait, in milliseconds
     * @param future the future that provides the completion message
     * @param timeoutError the error message used when the wait times out
     * @param interruptError the error message used when the waiting thread is interrupted
     * @return the completion message produced by the future
     * @throws TimeoutRuntimeException if the future does not complete before the timeout expires
     * @throws ExecutionRuntimeException if the future completes exceptionally
     * @throws InterruptedRuntimeException if the waiting thread is interrupted
     */
    protected M await(long timeout, CompletableFuture<M> future, String timeoutError, String interruptError) {
        try {
            return future.get(timeout, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            throw new TimeoutRuntimeException(timeoutError, e);
        } catch (ExecutionException e) {
            throw new ExecutionRuntimeException(e);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            throw new InterruptedRuntimeException(interruptError);
        }
    }
}
