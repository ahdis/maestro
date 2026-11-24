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
import net.ihe.gazelle.maestro.interpreter.business.ExecutionContext;
import net.ihe.gazelle.maestro.interpreter.business.MaestroSession;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class ExecutionContextImpl implements ExecutionContext {

    private final Map<String, MaestroSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void addSession(String sessionId, MaestroSession session) {
        sessions.put(sessionId, session);
    }

    @Override
    public MaestroSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    @Override
    public void removeSession(String sessionId) {
        sessions.remove(sessionId);
    }
}
