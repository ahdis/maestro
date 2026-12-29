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

import jakarta.websocket.CloseReason;
import jakarta.websocket.Session;
import net.ihe.gazelle.maestro.api.business.Maestro;
import net.ihe.gazelle.maestro.api.business.message.RestoreTestRun;
import net.ihe.gazelle.maestro.api.technical.dto.message.RestoreTestRunDTO;
import net.ihe.gazelle.maestro.quarkus.utils.ObjectFactory;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TestStreamDispatchTest {

    private final Maestro maestro = mock(Maestro.class);
    private final WebSocketSessionService sessions = mock(WebSocketSessionService.class);
    private final TestStreamSocketController controller =
            new TestStreamSocketController(null, null, null, maestro, sessions, null);
    private final Session socket = mock(Session.class);

    @Test
    void restoreBindsTheOriginalRunToTheNewConnection() throws IOException {
        when(socket.getId()).thenReturn("reconnected");
        Instant expiration = Instant.parse("2030-01-01T12:00:00Z");
        RestoreTestRun request = new RestoreTestRun()
                .setSessionId("original")
                .setExpirationTimestamp(expiration)
                .setTestRun(ObjectFactory.createTestRun());
        String message = new JacksonSerDes().serializeAsString(new RestoreTestRunDTO(request));

        controller.onMessage(socket, message);

        ArgumentCaptor<WebSocketSession> caller = ArgumentCaptor.forClass(WebSocketSession.class);
        verify(sessions).addSession(eq("reconnected"), caller.capture());
        assertEquals(expiration, caller.getValue().getExpirationTime());
        ArgumentCaptor<RestoreTestRun> restored = ArgumentCaptor.forClass(RestoreTestRun.class);
        verify(maestro).restoreTestRun(restored.capture(), same(caller.getValue()));
        assertEquals("original", restored.getValue().getSessionId());
    }

    @Test
    void malformedMessageClosesTheConnectionWithoutDispatching() throws IOException {
        controller.onMessage(socket, "{");

        ArgumentCaptor<CloseReason> reason = ArgumentCaptor.forClass(CloseReason.class);
        verify(socket).close(reason.capture());
        assertEquals(CloseReason.CloseCodes.UNEXPECTED_CONDITION, reason.getValue().getCloseCode());
        verifyNoInteractions(maestro, sessions);
    }

    @Test
    void disconnectRemovesOnlyTheClosedSession() {
        when(socket.getId()).thenReturn("disconnected");
        controller.onClose(socket);
        verify(sessions).removeSession("disconnected");
    }
}
