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

import io.vertx.core.Vertx;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import net.ihe.gazelle.maestro.api.business.Maestro;
import net.ihe.gazelle.maestro.api.business.MaestroSessionService;
import net.ihe.gazelle.maestro.api.business.message.*;
import net.ihe.gazelle.maestro.api.technical.dto.message.*;
import net.ihe.gazelle.maestro.quarkus.configuration.MaestroPermissions;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import net.ihe.gazelle.modelmarshaller.technical.serialization.DeserializationException;
import net.ihe.gazelle.modelmarshaller.technical.serialization.TextSerDes;
import net.ihe.gazelle.oidc.websocket.technical.ProtectedWebSocket;
import net.ihe.gazelle.security.business.Authz;
import net.ihe.gazelle.security.business.GazelleIdentity;
import net.ihe.gazelle.security.business.UnauthorizedException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Instant;

/**
 * WebSocket controller for handling test execution streams.
 * <p>
 * This endpoint allows clients to start test runs or test suite runs and to receive updates
 * asynchronously over a WebSocket connection. It also supports user interactions during
 * test execution.
 * </p>
 * <p>
 * The endpoint is located at <code>/v1/test-stream/run</code>.
 * </p>
 */
@RequestScoped
@ServerEndpoint("/v1/test-stream/run")
public class TestStreamSocketController {

    @ConfigProperty(name = "maestro.recording.live-outputs.enabled", defaultValue = "false")
    boolean liveOutputsEnabled;

    /**
     * Name of the interface.
     */
    public static final String INTERFACE_NAME = "Test Run Stream API";

    /**
     * Version of the interface.
     */
    public static final String INTERFACE_VERSION = "1.0";

    private static final Logger LOG = LoggerFactory.getLogger(TestStreamSocketController.class.getName());

    private final TextSerDes serDes = new JacksonSerDes();
    private final GazelleIdentity identity;
    private final Vertx vertx;
    private final Authz authz;
    private final Maestro maestro;
    private final WebSocketSessionService sessionService;
    private final MaestroSessionService maestroSessionService;

    /**
     * Creates a new TestStreamSocketController instance.
     *
     * @param identity       the current Gazelle identity used to authenticate incoming WebSocket messages
     * @param vertx          the Vert.x instance used to manage WebSocket connections
     * @param authz          the authorization service
     * @param maestro        the Maestro engine used to execute tests and test suites
     * @param sessionService the WebSocket session service used to manage WebSocket sessions
     * @param maestroSessionService the Maestro session service used to manage Maestro sessions
     */
    @Inject
    public TestStreamSocketController(
            GazelleIdentity identity,
            Vertx vertx,
            Authz authz,
            Maestro maestro,
            WebSocketSessionService sessionService,
            MaestroSessionService maestroSessionService) {
        this.identity = identity;
        this.vertx = vertx;
        this.authz = authz;
        this.maestro = maestro;
        this.sessionService = sessionService;
        this.maestroSessionService = maestroSessionService;
    }

    /**
     * Called when a new WebSocket connection is opened.
     *
     * @param session the newly opened WebSocket session
     */
    @OnOpen
    public void onOpen(Session session) {
        LOG.info("Test Stream Socket Connected: {}", session.getId());
    }

    /**
     * Called when a WebSocket connection is closed.
     *
     * @param session the WebSocket session being closed
     */
    @OnClose
    public void onClose(Session session) {
        LOG.info("Test Stream Socket Disconnected: {}", session.getId());
        sessionService.removeSession(session.getId());
    }

    /**
     * Called when a message is received from a WebSocket client.
     * <p>
     * Depending on the type of the message, it may start a test run, start a test suite run,
     * or complete a user interaction.
     * </p>
     *
     * @param session       the WebSocket session from which the message was received
     * @param messageString the raw message payload as a JSON string
     * @throws IOException              if an error occurs when closing the session due to invalid input or authentication failure
     * @throws DeserializationException if unable to deserialize the received message
     */
    @OnMessage
    @ProtectedWebSocket
    public void onMessage(Session session, String messageString) throws IOException {
        LOG.debug("Received message from session {}, characters={}", session.getId(), messageString.length());
        try {
            MessageDTO<?> message = serDes.deserialize(messageString, MessageDTO.class);
            WebSocketSession maestroCaller = sessionService.getSession(session.getId());
            switch (message) {
                case StartTestRunDTO startTestRunDTO -> {
                    authz.assertAuthorizedForIdentityOrganization(identity, MaestroPermissions.TEST_RUN);
                    StartTestRun startTestRun = startTestRunDTO.getBusinessObject();
                    WebSocketSession webSocketSession = initInternalSession(
                            session,
                            startTestRun.isLiveOutputs(),
                            startTestRun.getExpirationTimestamp());
                    maestro.executeTest(startTestRun, webSocketSession);
                }
                case StartTestSuiteRunDTO startTestSuiteRunDTO -> {
                    authz.assertAuthorizedForIdentityOrganization(identity, MaestroPermissions.TEST_RUN);
                    StartTestSuiteRun startTestSuiteRun = startTestSuiteRunDTO.getBusinessObject();
                    WebSocketSession webSocketSession = initInternalSession(
                            session,
                            startTestSuiteRun.isLiveOutputs(),
                            startTestSuiteRun.getExpirationTimestamp());
                    maestro.executeTestSuite(startTestSuiteRun, webSocketSession);
                }
                case RestoreTestRunDTO restoreTestRuns -> {
                    RestoreTestRun restoreTestRun = restoreTestRuns.getBusinessObject();
                    WebSocketSession webSocketSession = initInternalSession(
                            session,
                            liveOutputsEnabled,
                            restoreTestRun.getExpirationTimestamp());
                    maestro.restoreTestRun(restoreTestRun, webSocketSession);
                }
                case UserInteractionCompletedDTO userInteractionCompleted ->
                        maestroCaller.completeInteraction(userInteractionCompleted.getBusinessObject());
                case TransactionCompletedDTO transactionCompleted ->
                        maestroCaller.completeTransaction(transactionCompleted.getBusinessObject());
                case PutEvidenceDTO putEvidence -> {
                    PutEvidence evidence = putEvidence.getBusinessObject();

                    vertx.executeBlocking(() -> {
                        maestroCaller.assertEvidenceSession(evidence.getSessionId());
                        maestroSessionService.putEvidence(evidence);
                        return null;
                    }, true).onFailure(error -> closeOnUnexpectedError(session, error));
                }
                case DeleteEvidenceDTO deleteEvidence -> {
                    DeleteEvidence evidence = deleteEvidence.getBusinessObject();

                    vertx.executeBlocking(() -> {
                        maestroCaller.assertEvidenceSession(evidence.getSessionId());
                        maestroSessionService.deleteEvidence(evidence);
                        return null;
                    }, true).onFailure(error -> closeOnUnexpectedError(session, error));
                }
                case AbortExecutionDTO abortExecution -> {
                    maestro.abortExecution(abortExecution.getBusinessObject());
                    maestroCaller.abortExecution();
                }
                case SkipTestStepDTO skipTestStep -> {
                    maestro.skipTestStep(skipTestStep.getBusinessObject());
                    maestroCaller.cancelFutures();
                }
                case GradingCompletedDTO gradingCompleted ->
                        maestroCaller.completeGrading(gradingCompleted.getBusinessObject());
                default -> {
                    String error = "Unexpected message type: " + message.getClass().getName();
                    LOG.debug(error);
                }
            }
        } catch (DeserializationException e) {
            LOG.debug("Unable to parse test run", e.getCause());
            session.close(
                    new CloseReason(
                            CloseReason.CloseCodes.UNEXPECTED_CONDITION,
                            "Unable to parse test case, please contact an administrator."));
        } catch (IllegalArgumentException e) {
            LOG.debug("Test run is invalid", e);
            session.close(
                    new CloseReason(
                            CloseReason.CloseCodes.UNEXPECTED_CONDITION,
                            "Test case is invalid, please contact an administrator."));
        } catch (UnauthorizedException e) {
            LOG.debug(e.getMessage());
            session.close(
                    new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Unauthenticated"));
        } catch (Exception e) {
            LOG.error("Unexpected error during websocket test execution", e);
            session.close(
                    new CloseReason(
                            CloseReason.CloseCodes.UNEXPECTED_CONDITION,
                            "Unexpected error, please contact an administrator."));
        }
    }

    private WebSocketSession initInternalSession(Session session, boolean liveOutputs, Instant expirationTime) {
        WebSocketSession maestroCaller = new WebSocketSession(
                session,
                liveOutputsEnabled && liveOutputs
        ).setExpirationTime(expirationTime);
        sessionService.addSession(session.getId(), maestroCaller);
        return maestroCaller;
    }

    private void closeOnUnexpectedError(Session session, Throwable error) {
        LOG.error("Unexpected error during websocket test execution", error);
        try {
            session.close(new CloseReason(
                    CloseReason.CloseCodes.UNEXPECTED_CONDITION,
                    "Unexpected error, please contact an administrator."));
        } catch (IOException closeError) {
            LOG.debug("Unable to close websocket session", closeError);
        }
    }
}
