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
import net.ihe.gazelle.maestro.api.business.MaestroObserver;
import net.ihe.gazelle.maestro.api.business.message.AbortExecution;
import net.ihe.gazelle.maestro.api.business.message.RestoreTestRun;
import net.ihe.gazelle.maestro.api.business.message.SkipTestStep;
import net.ihe.gazelle.maestro.api.business.message.StartTestRun;
import net.ihe.gazelle.maestro.api.business.message.StartTestSuiteRun;
import net.ihe.gazelle.maestro.api.technical.dto.message.RestoreTestRunDTO;
import net.ihe.gazelle.maestro.quarkus.utils.ObjectFactory;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TestStreamDispatchTest {

    private final WebSocketSessionService sessions = new WebSocketSessionService();
    private RestoreTestRun restored;
    private MaestroObserver caller;
    private CloseReason closeReason;

    private final Maestro maestro = new Maestro() {
        @Override
        public void restoreTestRun(RestoreTestRun request, MaestroObserver observer) {
            assertNull(restored);
            restored = request;
            caller = observer;
        }

        @Override
        public void executeTestSuite(StartTestSuiteRun request, MaestroObserver observer) {
            fail("Unexpected test suite execution");
        }

        @Override
        public void executeTest(StartTestRun request, MaestroObserver observer) {
            fail("Unexpected test execution");
        }

        @Override
        public void abortExecution(AbortExecution request) {
            fail("Unexpected abort");
        }

        @Override
        public void skipTestStep(SkipTestStep request) {
            fail("Unexpected skip");
        }
    };
    private final TestStreamSocketController controller =
            new TestStreamSocketController(null, null, null, maestro, sessions, null);

    private Session socket(String id) {
        return (Session) Proxy.newProxyInstance(Session.class.getClassLoader(), new Class<?>[]{Session.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "getId" -> id;
                    case "close" -> {
                        assertNull(closeReason);
                        closeReason = (CloseReason) arguments[0];
                        yield null;
                    }
                    default -> throw new AssertionError("Unexpected socket call " + method);
                });
    }

    @Test
    void restoreBindsTheOriginalRunToTheNewConnection() throws IOException {
        Instant expiration = Instant.parse("2030-01-01T12:00:00Z");
        RestoreTestRun request = new RestoreTestRun()
                .setSessionId("original")
                .setExpirationTimestamp(expiration)
                .setTestRun(ObjectFactory.createTestRun());
        String message = new JacksonSerDes().serializeAsString(new RestoreTestRunDTO(request));

        controller.onMessage(socket("reconnected"), message);

        assertNull(closeReason);
        WebSocketSession session = sessions.getSession("reconnected");
        assertNotNull(session);
        assertEquals(expiration, session.getExpirationTime());
        assertSame(session, caller);
        assertEquals("original", restored.getSessionId());
    }

    @Test
    void malformedMessageClosesTheConnectionWithoutDispatching() throws IOException {
        controller.onMessage(socket("malformed"), "{");

        assertNotNull(closeReason);
        assertEquals(CloseReason.CloseCodes.UNEXPECTED_CONDITION, closeReason.getCloseCode());
        assertNull(restored);
        assertNull(sessions.getSession("malformed"));
    }

    @Test
    void disconnectRemovesOnlyTheClosedSession() {
        Session disconnected = socket("disconnected");
        WebSocketSession active = new WebSocketSession(socket("active"));
        sessions.addSession("disconnected", new WebSocketSession(disconnected));
        sessions.addSession("active", active);

        controller.onClose(disconnected);

        assertNull(sessions.getSession("disconnected"));
        assertSame(active, sessions.getSession("active"));
    }
}
