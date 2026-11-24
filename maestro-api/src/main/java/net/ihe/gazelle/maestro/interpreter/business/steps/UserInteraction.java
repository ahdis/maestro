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

package net.ihe.gazelle.maestro.interpreter.business.steps;

import net.ihe.gazelle.lang.ExecutionRuntimeException;
import net.ihe.gazelle.lang.InterruptedRuntimeException;
import net.ihe.gazelle.lang.TimeoutRuntimeException;
import net.ihe.gazelle.maestro.api.business.message.UserInteractionCompleted;
import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.api.business.test.SupportedInput;
import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.interpreter.business.MaestroSession;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class UserInteraction extends Step {

    public static final String TYPE = "USER_INTERACTION";

    private String interactionTitle;
    private String message;
    private List<SupportedInput> interactionInputs = new ArrayList<>();

    @Override
    public StepRunReport execute(MaestroSession session) {
        session.onStepRunStarted(name + " " + TYPE);
        session.message(description);
        CompletableFuture<UserInteractionCompleted> future = session.interactWithUser(message);

        try {
            UserInteractionCompleted userInteractionCompleted = future.get(20000, TimeUnit.MILLISECONDS);
            for (Property property : userInteractionCompleted.getInputs()) {
                session.setVariable(property.getName(), property.getValue());
            }
            session.onStepRunFinished(name + " " + TYPE);
            return new StepRunReport()
                    .setStepName(name)
                    .setType(TYPE)
                    .setResult(StepResult.DONE);
        } catch (TimeoutException e) {
            throw new TimeoutRuntimeException("Timeout while waiting for user", e);
        } catch (ExecutionException e) {
            throw new ExecutionRuntimeException(e);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            throw new InterruptedRuntimeException("Interrupted while waiting for user");
        }
    }

    public String getInteractionTitle() {
        return interactionTitle;
    }

    public UserInteraction setInteractionTitle(String interactionTitle) {
        this.interactionTitle = interactionTitle;
        return this;
    }

    public String getMessage() {
        return message;
    }

    public UserInteraction setMessage(String message) {
        this.message = message;
        return this;
    }

    public List<SupportedInput> getInteractionInputs() {
        return interactionInputs;
    }

    public UserInteraction setInteractionInputs(List<SupportedInput> interactionInputs) {
        this.interactionInputs = interactionInputs;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof UserInteraction that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(interactionTitle, that.interactionTitle)
                && Objects.equals(message, that.message)
                && Objects.equals(interactionInputs, that.interactionInputs);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), interactionTitle, message, interactionInputs);
    }
}
