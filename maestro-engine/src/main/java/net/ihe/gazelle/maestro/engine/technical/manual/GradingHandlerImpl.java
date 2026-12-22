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
import net.ihe.gazelle.maestro.api.business.grading.GradingHandler;
import net.ihe.gazelle.maestro.api.business.message.AskGrading;
import net.ihe.gazelle.maestro.api.business.message.GradingCompleted;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Implementation of {@link GradingHandler} that delegates grading
 * events to a {@link MaestroObserver}.
 */
public class GradingHandlerImpl extends ManualStepHandler<GradingCompleted> implements GradingHandler {

    /**
     * Creates a new {@code GradingHandlerImpl} using the specified observer.
     *
     * @param observer the {@link MaestroObserver} that will receive user interaction events
     */
    public GradingHandlerImpl(MaestroObserver observer) {
        super(observer);
    }

    @Override
    public GradingCompleted askGrading(List<String> criteria, long timeout) {
        CompletableFuture<GradingCompleted> future = observer.askGrading(
                new AskGrading().setCriteria(criteria)
        );

        return await(timeout, future,
                "Timeout while waiting for grading",
                "Interrupted while waiting for grading");
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
