/*
 * Copyright 2025-2026 IHE International.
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

package net.ihe.gazelle.maestro.quarkus.websocket;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.websocket.*;
import net.ihe.gazelle.lang.ExecutionRuntimeException;
import net.ihe.gazelle.lang.TimeoutRuntimeException;
import net.ihe.gazelle.maestro.api.business.message.*;
import net.ihe.gazelle.maestro.api.business.testreport.CriterionResult;
import net.ihe.gazelle.maestro.api.business.testreport.GradingCriterion;
import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.TestReport;
import net.ihe.gazelle.maestro.api.technical.dto.message.*;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import net.ihe.gazelle.modelmarshaller.technical.serialization.DeserializationException;
import net.ihe.gazelle.modelmarshaller.technical.serialization.TextSerDes;
import net.ihe.gazelle.security.mocks.OIDCJWTGenerator;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;

@ClientEndpoint
@ApplicationScoped
public class TestWebSocketClient {

    private static final int TIMEOUT_SECONDS = 150;

    private final TextSerDes serDes = new JacksonSerDes();
    private static final Map<String, CompletableFuture<String>> MAESTRO_SESSION_IDS = new ConcurrentHashMap<>();
    private static final Map<String, CompletableFuture<ExecutionFinished>> EXECUTIONS = new ConcurrentHashMap<>();
    private static final Map<String, CompletableFuture<Void>> TRANSACTION_REQUESTS = new ConcurrentHashMap<>();
    private static final Set<String> HELD_TRANSACTION_RESPONSES = ConcurrentHashMap.newKeySet();
    private static final Map<String, CompletableFuture<String>> ERRORS = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session) {
        MAESTRO_SESSION_IDS.put(session.getId(), new CompletableFuture<>());
        EXECUTIONS.put(session.getId(), new CompletableFuture<>());
        TRANSACTION_REQUESTS.put(session.getId(), new CompletableFuture<>());
        ERRORS.put(session.getId(), new CompletableFuture<>());
    }

    @OnMessage
    public void onMessage(Session session, String msg) {
        try {
            MessageDTO<?> message = serDes.deserialize(msg, MessageDTO.class);
            if (message instanceof TestRunStartedDTO started) {
                maestroSessionFuture(session.getId()).complete(started.getMaestroSessionId());
            }
            if (message instanceof ExecutionFinishedDTO executionFinishedDTO) {
                executionFuture(session.getId()).complete(executionFinishedDTO.getBusinessObject());
            }
            if (message instanceof ErrorDTO errorDTO) {
                errorFuture(session.getId()).complete(errorDTO.getErrorMessage());
            }
            if (message instanceof AskTransactionDTO) {
                if (HELD_TRANSACTION_RESPONSES.contains(session.getId())) {
                    transactionRequestFuture(session.getId()).complete(null);
                } else {
                    sendTransactionCompleted(session);
                }
            }
            if (message instanceof AskGradingDTO askGradingDTO) {
                sendGradingCompleted(session, askGradingDTO.getBusinessObject());
            }
        } catch (DeserializationException _) {
            // Do nothing
        }
    }

    @OnClose
    public void onClose(Session session, CloseReason reason) {
        errorFuture(session.getId()).complete(reason.getReasonPhrase());
    }

    @OnError
    public void onError(Session session, Throwable error) {
        if (session != null) {
            errorFuture(session.getId()).complete(error.getMessage());
        }
    }

    void sendTransactionCompleted(Session session) {
        TransactionCompleted completed = new TransactionCompleted()
                .setUserId("Unit Test")
                .setSessionId(session.getId())
                .setDateTime(Instant.now());
        String token = OIDCJWTGenerator.getValidJwt();
        String response = serDes.serializeAsString(new TransactionCompletedDTO(completed, token));
        session.getAsyncRemote().sendText(response);
    }

    private void sendGradingCompleted(Session session, AskGrading askGrading) {
        GradingCompleted gradingCompleted = new GradingCompleted()
                .setGradingCriteria(askGrading.getCriteria().stream()
                        .map(description -> new GradingCriterion()
                                .setDescription(description)
                                .setCriterionResult(CriterionResult.PASSED))
                        .toList())
                .setUserId("Unit Test")
                .setSessionId(session.getId())
                .setResult(StepResult.PASSED)
                .setDateTime(Instant.now());
        String token = OIDCJWTGenerator.getValidJwt();
        String response = serDes.serializeAsString(new GradingCompletedDTO(gradingCompleted, token));
        session.getAsyncRemote().sendText(response);
    }

    public void holdTransactionResponses(String sessionId) {
        HELD_TRANSACTION_RESPONSES.add(sessionId);
    }

    public void awaitTransactionRequest(String sessionId) {
        try {
            transactionRequestFuture(sessionId).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            throw new TimeoutRuntimeException(e);
        } catch (ExecutionException e) {
            throw new ExecutionRuntimeException(e);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
    }

    public String getMaestroSessionId(String sessionId) {
        try {
            return maestroSessionFuture(sessionId).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            throw new TimeoutRuntimeException(e);
        } catch (ExecutionException e) {
            throw new ExecutionRuntimeException(e);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    public TestReport getTestReport(String sessionId) {
        try {
            return executionFuture(sessionId).get(TIMEOUT_SECONDS, TimeUnit.SECONDS).getReport();
        } catch (TimeoutException e) {
            throw new TimeoutRuntimeException(e);
        } catch (ExecutionException e) {
            throw new ExecutionRuntimeException(e);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    public String getError(String sessionId) {
        try {
            return errorFuture(sessionId).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            throw new TimeoutRuntimeException(e);
        } catch (ExecutionException e) {
            throw new ExecutionRuntimeException(e);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    public static void clear(String sessionId) {
        MAESTRO_SESSION_IDS.remove(sessionId);
        EXECUTIONS.remove(sessionId);
        TRANSACTION_REQUESTS.remove(sessionId);
        HELD_TRANSACTION_RESPONSES.remove(sessionId);
        ERRORS.remove(sessionId);
    }

    private static CompletableFuture<String> maestroSessionFuture(String sessionId) {
        return MAESTRO_SESSION_IDS.computeIfAbsent(sessionId, ignored -> new CompletableFuture<>());
    }

    private static CompletableFuture<Void> transactionRequestFuture(String sessionId) {
        return TRANSACTION_REQUESTS.computeIfAbsent(sessionId, ignored -> new CompletableFuture<>());
    }

    private static CompletableFuture<ExecutionFinished> executionFuture(String sessionId) {
        return EXECUTIONS.computeIfAbsent(sessionId, ignored -> new CompletableFuture<>());
    }

    private static CompletableFuture<String> errorFuture(String sessionId) {
        return ERRORS.computeIfAbsent(sessionId, ignored -> new CompletableFuture<>());
    }
}
