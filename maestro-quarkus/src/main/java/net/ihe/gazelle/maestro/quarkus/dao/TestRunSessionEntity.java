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

package net.ihe.gazelle.maestro.quarkus.dao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import net.ihe.gazelle.maestro.engine.business.context.TestRunSession;
import net.ihe.gazelle.maestro.quarkus.dto.TestRunSessionDTO;
import net.ihe.gazelle.modelmarshaller.technical.jackson.JacksonSerDes;

import java.time.Instant;

/**
 * JPA entity representing a persisted test run session.
 * <p>
 * Stores the session identifier, expiration date and serialized session payload
 * in the test_run_session table. The serialized payload is converted to and
 * from the {@code TestRunSession} domain object through {@code TestRunSessionDTO}
 * using Jackson-based serialization.
 */
@Entity
@Table(name = "test_run_session")
public class TestRunSessionEntity {

    @Id
    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "expirationDateTime")
    private Instant expirationDateTime;

    @Column(name = "session", columnDefinition = "TEXT")
    private String session;

    /**
     * Default constructor
     */
    public TestRunSessionEntity() {
        // for JPA
    }

    /**
     * Creates a persisted test run session entity with the specified session identifier,
     * expiration date and session payload.
     * <p>
     * The provided test run session is converted to a DTO and serialized for storage.
     *
     * @param sessionId unique identifier of the test run session
     * @param expirationDateTime date and time at which the session expires
     * @param testRunSession test run session to serialize and persist
     */
    public TestRunSessionEntity(String sessionId, Instant expirationDateTime, TestRunSession testRunSession) {
       this.sessionId = sessionId;
       this.expirationDateTime = expirationDateTime;
       this.session = new JacksonSerDes().serializeAsString(new TestRunSessionDTO(testRunSession));
    }

    /**
     * Returns the unique identifier of the persisted test run session.
     *
     * @return the session identifier
     */
    public String getSessionId() {
        return sessionId;
    }

    /**
     * Sets the unique identifier of the persisted test run session.
     *
     * @param sessionId the session identifier
     * @return this test run session entity
     */
    public TestRunSessionEntity setSessionId(String sessionId) {
        this.sessionId = sessionId;
        return this;
    }

    /**
     * Returns the date and time at which the persisted test run session expires.
     *
     * @return the expiration date and time of the test run session
     */
    public Instant getExpirationDateTime() {
        return expirationDateTime;
    }

    /**
     * Sets the date and time at which the persisted test run session expires.
     *
     * @param expirationDateTime the expiration date and time of the test run session
     * @return this test run session entity
     */
    public TestRunSessionEntity setExpirationDateTime(Instant expirationDateTime) {
        this.expirationDateTime = expirationDateTime;
        return this;
    }

    /**
     * Returns the test run session associated with this persisted entity.
     *
     * @return the test run session
     */
    public TestRunSession getSession() {
        return toDomain();
    }

    /**
     * Sets the test run session associated with this persisted entity.
     *
     * @param session the test run session
     * @return this test run session entity
     */
    public TestRunSessionEntity setSession(TestRunSession session) {
        this.session = new JacksonSerDes().serializeAsString(new TestRunSessionDTO(session));
        return this;
    }

    /**
     * Returns the test run session associated with this persisted entity.
     *
     * @return the test run session
     */
    public TestRunSession toDomain() {
        return new JacksonSerDes().deserialize(session, TestRunSessionDTO.class).getBusinessObject();
    }
}
