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

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import net.ihe.gazelle.maestro.api.technical.dto.message.GradingCompletedDTO;
import net.ihe.gazelle.maestro.api.technical.dto.message.MessageDTO;
import net.ihe.gazelle.maestro.api.technical.dto.message.UserInteractionCompletedDTO;
import net.ihe.gazelle.maestro.interpreter.business.ExecutionContext;
import net.ihe.gazelle.maestro.interpreter.business.Maestro;
import net.ihe.gazelle.maestro.interpreter.business.MaestroImpl;
import net.ihe.gazelle.maestro.interpreter.business.MaestroSession;
import net.ihe.gazelle.maestro.interpreter.technical.StartTestInterpreter;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import net.ihe.gazelle.modelmarshaller.technical.serialization.DeserializationException;
import net.ihe.gazelle.modelmarshaller.technical.serialization.TextSerDes;
import net.ihe.gazelle.security.business.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@ApplicationScoped
@ServerEndpoint("/v2/test-stream/run")
public class InterpreterWebSocket {

    private static final Logger LOG = LoggerFactory.getLogger(InterpreterWebSocket.class);

    private final TextSerDes serDes = new JacksonSerDes();
    private final ExecutionContext context;
    private final Maestro maestro;

    @Inject
    public InterpreterWebSocket(ExecutionContext context) {
        this.context = context;
        maestro = new MaestroImpl();
    }

    @OnOpen
    public void onOpen(Session session) {
        LOG.info("Interpreter Connected: {}", session.getId());
        context.addSession(session.getId(), new WebSocketSession(session));
    }

    @OnClose
    public void onClose(Session session) {
        LOG.info("Interpreter Disconnected: {}", session.getId());
        context.removeSession(session.getId());
    }

    @OnMessage
    public void onMessage(Session session, String messageString) throws IOException {
        LOG.info("Interpreter Received Message");
        try {
            MessageDTO<?> message = serDes.deserialize(messageString, MessageDTO.class);
            MaestroSession maestroSession = context.getSession(session.getId());
            switch (message) {
                case StartTestInterpreter startTestRun ->
                        maestro.executeTest(startTestRun.getBusinessObject(), maestroSession);
                case UserInteractionCompletedDTO userInteractionCompleted ->
                        maestroSession.completeInteraction(userInteractionCompleted.getBusinessObject());
                case GradingCompletedDTO gradingCompleted ->
                        maestroSession.completeGrading(gradingCompleted.getBusinessObject());
                default -> {
                    String error = "Unexpected message type: " + message.getClass().getName();
                    LOG.debug(error);
                }
            }
        } catch (DeserializationException e) {
            LOG.debug("Unable to parse test run", e);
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
}
