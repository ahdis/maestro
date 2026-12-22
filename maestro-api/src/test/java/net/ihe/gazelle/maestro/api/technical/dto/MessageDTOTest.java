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

package net.ihe.gazelle.maestro.api.technical.dto;

import net.ihe.gazelle.maestro.api.business.message.AbortExecution;
import net.ihe.gazelle.maestro.api.business.message.StartTestRun;
import net.ihe.gazelle.maestro.api.technical.dto.message.AbortExecutionDTO;
import net.ihe.gazelle.maestro.api.technical.dto.message.StartTestRunDTO;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessageDTOTest {

    @Test
    void shouldMapStartTestRunFieldsAndAuthorization() {
        StartTestRunDTO dto = new StartTestRunDTO();
        dto.setTestSessionId("test-session");
        dto.setTimeoutSeconds(120L);
        dto.setPersist(true);
        dto.setLiveOutputs(true);
        dto.setAuthorization("Bearer token");

        StartTestRun message = dto.getBusinessObject();
        assertEquals("test-session", dto.getTestSessionId());
        assertTrue(dto.isPersist());
        assertTrue(dto.isLiveOutputs());
        assertEquals("Bearer token", dto.getAuthorization());
        assertTrue(dto.getTimeoutSeconds() >= 119L);
        assertTrue(dto.getTimeoutSeconds() <= 120L);
        assertNotNull(message.getExpirationTimestamp());
        assertTrue(message.getExpirationTimestamp().isAfter(Instant.now()));
        assertSame(StartTestRun.class, dto.getBusinessObjectClass());
    }

    @Test
    void shouldMapAbortExecutionFieldsAndDateTime() {
        AbortExecutionDTO dto = new AbortExecutionDTO(new AbortExecution(), "secret");
        Instant dateTime = Instant.parse("2026-11-05T12:00:00Z");
        String dateTimeText = dateTime.toString();
        dto.setMaestroSessionId("session");
        dto.setUserId("user");
        dto.setDateTime(dateTimeText);

        AbortExecution message = dto.getBusinessObject();
        assertEquals("session", dto.getMaestroSessionId());
        assertEquals("user", dto.getUserId());
        assertEquals(dateTime, message.getDateTime());
        assertEquals(dateTime, OffsetDateTime.parse(dto.getDateTime()).toInstant());
        assertEquals("secret", dto.getAuthorization());
        assertSame(AbortExecution.class, dto.getBusinessObjectClass());

        dto.setDateTime(null);
        assertEquals(dateTime, message.getDateTime());
        AbortExecutionDTO emptyDto = new AbortExecutionDTO();
        assertNull(emptyDto.getDateTime());
    }
}
