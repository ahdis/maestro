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

package net.ihe.gazelle.maestro.quarkus.websocket.interpreter;

import jakarta.websocket.Session;
import net.ihe.gazelle.lang.IORuntimeException;
import net.ihe.gazelle.maestro.api.business.message.GradingCompleted;
import net.ihe.gazelle.maestro.api.business.message.UserInteractionCompleted;
import net.ihe.gazelle.maestro.interpreter.business.MaestroSession;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class WebSocketSession implements MaestroSession {

    private final Session session;
    private final Map<String, Object> variables = new ConcurrentHashMap<>();
    private CompletableFuture<UserInteractionCompleted> interactionFuture;
    private CompletableFuture<GradingCompleted> gradingFuture;

    public WebSocketSession(Session session) {
        this.session = session;
    }

    @Override
    public Object getVariable(String name) {
        return variables.get(name);
    }

    @Override
    public void setVariable(String name, Object value) {
        variables.put(name, value);
    }

    @Override
    public void message(String message) {
        this.session.getAsyncRemote().sendText(message);
    }

    @Override
    public void onTestRunStarted(String testRunStarted) {
        this.session.getAsyncRemote().sendText("Test run started : '" + testRunStarted + "'");
    }

    @Override
    public void onStepRunStarted(String stepRunStarted) {
        this.session.getAsyncRemote().sendText("Step run started : " + stepRunStarted);
    }

    @Override
    public CompletableFuture<UserInteractionCompleted> interactWithUser(String message) {
        this.session.getAsyncRemote().sendText("User interaction : " + message);
        this.interactionFuture = new CompletableFuture<>();
        return interactionFuture;
    }

    @Override
    public void completeInteraction(UserInteractionCompleted userInteractionCompleted) {
        if (interactionFuture != null && !interactionFuture.isDone()) {
            interactionFuture.complete(userInteractionCompleted);
        }
    }

    @Override
    public void onStepRunFinished(String stepRunFinished) {
        this.session.getAsyncRemote().sendText("Step run finished : " + stepRunFinished);
    }

    @Override
    public void onTestRunFinished(String testRunFinished) {
        this.session.getAsyncRemote().sendText("Test run finished : '" + testRunFinished + "'");
    }

    @Override
    public void onExecutionFinished(String executionFinished) {
        this.session.getAsyncRemote().sendText("Execution finished : '" + executionFinished + "'");
    }

    @Override
    public CompletableFuture<GradingCompleted> askGrading(String message) {
        this.session.getAsyncRemote().sendText("Grading : " + message);
        this.gradingFuture = new CompletableFuture<>();
        return gradingFuture;
    }

    @Override
    public void completeGrading(GradingCompleted gradingCompleted) {
        if (gradingFuture != null && !gradingFuture.isDone()) {
            gradingFuture.complete(gradingCompleted);
        }
    }

    @Override
    public void closeSession() {
        if (session.isOpen()) {
            try {
                session.close();
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }
    }
}
