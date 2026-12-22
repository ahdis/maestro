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

package net.ihe.gazelle.maestro.api.business.property;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PropertyBindingPayloadTest {

    @Test
    void shouldDefaultSchemaAndKeepBindingsDefensive() {
        PropertyBindingPayload payload = new PropertyBindingPayload();
        PropertyBindingPayload.Binding binding = new PropertyBindingPayload.Binding()
                .setTargetKind("assertion")
                .setTargetId("assertion-1")
                .setReferenceName("document")
                .setPropertyName("content")
                .setFileName("report.xml")
                .setMimeType("application/xml");
        List<PropertyBindingPayload.Binding> source = new ArrayList<>(List.of(binding));

        assertEquals(PropertyBindingPayload.SCHEMA_VERSION, payload.getSchemaVersion());
        assertSame(payload, payload.setStepType("VALIDATION"));
        assertSame(payload, payload.setBindings(source));
        source.clear();

        List<PropertyBindingPayload.Binding> returned = payload.getBindings();
        assertEquals("VALIDATION", payload.getStepType());
        assertEquals(1, returned.size());
        assertNotSame(returned, payload.getBindings());
        returned.clear();
        assertEquals(1, payload.getBindings().size());
        assertEquals("assertion", binding.getTargetKind());
        assertEquals("assertion-1", binding.getTargetId());
        assertEquals("document", binding.getReferenceName());
        assertEquals("content", binding.getPropertyName());
        assertEquals("report.xml", binding.getFileName());
        assertEquals("application/xml", binding.getMimeType());
    }

    @Test
    void shouldNormalizeNullBindingsAndIgnoreNullAddedBindings() {
        PropertyBindingPayload payload = new PropertyBindingPayload().setBindings(null);

        assertTrue(payload.getBindings().isEmpty());
        assertSame(payload, payload.addBinding(null));
        assertTrue(payload.getBindings().isEmpty());
        assertSame(payload, payload.addBinding(new PropertyBindingPayload.Binding()));
        assertEquals(1, payload.getBindings().size());
    }
}
