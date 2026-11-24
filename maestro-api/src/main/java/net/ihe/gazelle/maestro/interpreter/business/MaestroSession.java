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

package net.ihe.gazelle.maestro.interpreter.business;

import net.ihe.gazelle.maestro.api.business.message.*;

import java.util.concurrent.CompletableFuture;

public interface MaestroSession {

    Object getVariable(String name);

    void setVariable(String name, Object value);

    void message(String message);

    void onTestRunStarted(String testRunStarted);

    void onStepRunStarted(String stepRunStarted);

    CompletableFuture<UserInteractionCompleted> interactWithUser(String message);

    void completeInteraction(UserInteractionCompleted userInteractionCompleted);

    void onStepRunFinished(String stepRunFinished);

    void onTestRunFinished(String testRunFinished);

    void onExecutionFinished(String executionFinished);

    CompletableFuture<GradingCompleted> askGrading(String message);

    void completeGrading(GradingCompleted gradingCompleted);

    void closeSession();
}
