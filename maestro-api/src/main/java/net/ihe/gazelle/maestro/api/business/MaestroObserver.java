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

package net.ihe.gazelle.maestro.api.business;

import net.ihe.gazelle.maestro.api.business.message.*;
import net.ihe.gazelle.maestro.api.business.message.Error;
import net.ihe.gazelle.maestro.api.business.property.Property;

import java.util.concurrent.CompletableFuture;

/**
 * Observer interface for receiving updates during test execution.
 */
public interface MaestroObserver {

    /**
     * Records an accepted evidence value before it is added to the execution report.
     *
     * @param evidence detached evidence supplied by the caller
     * @return detached recorded value, or the original representation when recording is disabled
     */
    default Property recordEvidence(Property evidence) {
        return evidence.copy();
    }

    /**
     * Publishes an evidence reference after the session has accepted it.
     *
     * @param evidence accepted evidence, including its original revision timestamp
     */
    default void onEvidenceRecorded(PutEvidence evidence) {
        // Override when recorded evidence notifications are supported.
    }

    /**
     * Called when a test run starts.
     *
     * @param testRunStarted information about the started test run
     */
    default void onTestRunStarted(TestRunStarted testRunStarted) {
        // Override only if needed
    }

    /**
     * Called when a step run starts.
     *
     * @param stepRunStarted information about the started step run
     */
    default void onStepRunStarted(StepRunStarted stepRunStarted) {
        // Override only if needed
    }

    /**
     * Interacts with the user during test execution.
     *
     * @param interactWithUser the user interaction request
     * @return a CompletableFuture that completes when the interaction is finished
     */
    CompletableFuture<UserInteractionCompleted> interactWithUser(InteractWithUser interactWithUser);

    /**
     * Requests confirmation that a transaction has been completed during test execution.
     *
     * @param askTransaction the transaction completion request
     * @return a {@code CompletableFuture} that completes with the transaction completion details
     */
    CompletableFuture<TransactionCompleted> askTransaction(AskTransaction askTransaction);

    /**
     * Called when a step run finishes.
     *
     * @param stepRunFinished information about the finished step run
     */
    default void onStepRunFinished(StepRunFinished stepRunFinished) {
        // Override only if needed
    }

    /**
     * Called when a test run finishes.
     *
     * @param testRunFinished information about the finished test run
     */
    default void onTestRunFinished(TestRunFinished testRunFinished) {
        // Override only if needed
    }

    /**
     * Called when the entire execution finishes.
     *
     * @param executionFinished information about the finished execution
     */
    void onExecutionFinished(ExecutionFinished executionFinished);

    /**
     * Ask for manual grading during test execution.
     *
     * @param askGrading the grading request containing details such as description, criterion, and timeout
     * @return a {@code CompletableFuture} that will complete with an instance of {@code GradingCompleted}
     * when the grading result is available
     */
    CompletableFuture<GradingCompleted> askGrading(AskGrading askGrading);

    /**
     * Called when an error occurs during test execution.
     *
     * @param error the restore error event
     */
    void onError(Error error);
}
