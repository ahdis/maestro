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

package net.ihe.gazelle.maestro.api.business.message;

import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class MessageTest {

    @Test
    void shouldCalculateExplicitAndDefaultTimeouts() {
        Instant beforeExplicitTimeout = Instant.now();
        Instant explicitTimeout = Message.getTimeout(30L);
        Instant afterExplicitTimeout = Instant.now();

        assertFalse(explicitTimeout.isBefore(beforeExplicitTimeout.plusSeconds(30)));
        assertFalse(explicitTimeout.isAfter(afterExplicitTimeout.plusSeconds(30)));

        Instant beforeDefaultTimeout = Instant.now();
        Instant defaultTimeout = Message.getTimeout(null);
        Instant afterDefaultTimeout = Instant.now();
        Instant expectedMinimum = beforeDefaultTimeout.plusMillis(
                net.ihe.gazelle.maestro.api.business.test.Test.TEST_DEFAULT_TIMEOUT_MILLIS);
        Instant expectedMaximum = afterDefaultTimeout.plusMillis(
                net.ihe.gazelle.maestro.api.business.test.Test.TEST_DEFAULT_TIMEOUT_MILLIS);
        assertFalse(defaultTimeout.isBefore(expectedMinimum));
        assertFalse(defaultTimeout.isAfter(expectedMaximum));
    }

    @Test
    void putEvidenceShouldExposeFieldsAndCompareByValue() {
        PutEvidence first = new PutEvidence()
                .setSessionId("session")
                .setRunId(3)
                .setStepName("step")
                .setContent(new StringProperty("evidence", "recorded"));
        PutEvidence different = new PutEvidence().setSessionId("another-session");

        assertEquals("session", first.getSessionId());
        assertEquals(3, first.getRunId());
        assertEquals("step", first.getStepName());
        assertEquals("recorded", first.getContent().getValue());
        assertNotEquals(first, different);
    }
}
