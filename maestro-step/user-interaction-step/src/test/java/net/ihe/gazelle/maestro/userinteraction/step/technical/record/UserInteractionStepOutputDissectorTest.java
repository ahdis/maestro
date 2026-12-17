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

package net.ihe.gazelle.maestro.userinteraction.step.technical.record;

import net.ihe.gazelle.maestro.api.business.property.ByteArrayItemProperty;
import net.ihe.gazelle.maestro.api.business.property.ByteArrayProperty;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.api.business.testreport.TestReport;
import net.ihe.gazelle.maestro.spi.business.recording.FutureReferenceCallbackRegistry;
import net.ihe.gazelle.maestro.spi.business.recording.StepOutputPlan;
import net.ihe.gazelle.maestro.spi.business.recording.StepOutputPlanDissectorFactory;
import net.ihe.gazelle.maestro.spi.business.recording.plan.AttachmentPlan;
import net.ihe.gazelle.maestro.spi.business.recording.plan.FutureReferencePlan;
import net.ihe.gazelle.maestro.spi.business.recording.plan.ItemPlan;
import net.ihe.gazelle.maestro.userinteraction.step.business.UserInteractionStepDefinition;
import net.ihe.gazelle.modelmarshaller.technical.marshalling.MarshallingException;
import net.ihe.gazelle.modelmarshaller.technical.marshalling.TextMarshaller;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;

import static org.junit.jupiter.api.Assertions.*;

class UserInteractionStepOutputDissectorTest {

    private static final TextMarshaller<TestReport> TEST_REPORT_MARSHALLER = new TextMarshaller<>() {

        @Override
        public byte[] marshall(TestReport report) throws MarshallingException {
            return marshallAsString(report).getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public TestReport unmarshall(byte[] payload) {
            throw new UnsupportedOperationException();
        }
    };

    private final UserInteractionStepOutputDissector dissector = new UserInteractionStepOutputDissector();

    @Test
    void recordsFileOnceAndReplacesBothReportViews() {
        ByteArrayProperty file = new ByteArrayProperty("document", new byte[]{1, 2})
                .setFileName("patient.xml")
                .setMimeType("text/xml");
        StepRunReport report = new StepRunReport()
                .setInputs(List.of(file.copy()))
                .setOutputs(List.of(file.copy(), new StringProperty("patientId", "123")));
        ItemPlan<TestReport> root = new ItemPlan<>("TEST_REPORT", new TestReport(), TEST_REPORT_MARSHALLER);
        TestFutureReferenceCallbackRegistry registry = new TestFutureReferenceCallbackRegistry();
        AtomicReference<String> reusedAttachment = new AtomicReference<>();
        registry.registerCallback("documentToValidate", (name, identifier) -> reusedAttachment.set(identifier));
        dissector.dissect(new StepOutputPlan(root, report, "http://dh", registry, Map.of("document", "documentToValidate")));
        assertEquals(1, root.futureReferencePlans().size());
        FutureReferencePlan<TestReport> future = root.futureReferencePlans().getFirst();
        AttachmentPlan attachment = (AttachmentPlan) future.referencePlan().getTarget();
        assertEquals("patient.xml", attachment.filename());
        assertEquals("document", future.referencePlan().getName());
        future.mutation().mutateReference(new TestReport(), "document", "attachment-1");
        ByteArrayItemProperty output = (ByteArrayItemProperty) report.getOutputs().getFirst();
        ByteArrayItemProperty input = (ByteArrayItemProperty) report.getInputs().getFirst();
        assertEquals("attachment-1", reusedAttachment.get());
        assertEquals("/attachments/attachment-1", output.getReference());
        assertEquals(output.getReference(), input.getReference());
        assertNull(output.getValue());
        assertNull(input.getValue());
        assertEquals("text/xml", output.getMimeType());
        assertNotSame(input, output);
        assertEquals("123", report.getOutputs().get(1).getValue());
    }

    @Test
    void existingAttachmentIsReusedAndNotifiesConsumersOnRetry() {
        ByteArrayItemProperty file = new ByteArrayItemProperty("document", null).setReference("/attachments/att-existing");
        file.setFileName("patient.xml");
        StepRunReport report = new StepRunReport()
                .setInputs(List.of(file))
                .setOutputs(List.of(file));
        ItemPlan<TestReport> root = new ItemPlan<>("TEST_REPORT", new TestReport(), TEST_REPORT_MARSHALLER);
        TestFutureReferenceCallbackRegistry registry = new TestFutureReferenceCallbackRegistry();
        AtomicReference<String> resolved = new AtomicReference<>();
        registry.registerCallback("documentToValidate", (name, identifier) -> resolved.set(identifier));
        dissector.dissect(new StepOutputPlan(root, report, "http://dh", registry, Map.of("document", "documentToValidate")));
        FutureReferencePlan<TestReport> future = root.futureReferencePlans().getFirst();
        assertEquals("att-existing", future.referencePlan().getTarget());
        future.mutation().mutateReference(new TestReport(), "document", "att-existing");
        assertEquals("att-existing", resolved.get());
        assertEquals("patient.xml", ((ByteArrayItemProperty) report.getOutputs().getFirst()).getFileName());
    }

    @Test
    void serviceLoaderDiscoversInteractionDissector() {
        ServiceLoader<StepOutputPlanDissectorFactory> factories = ServiceLoader.load(StepOutputPlanDissectorFactory.class);
        assertTrue(factories.stream().map(ServiceLoader.Provider::get)
                .anyMatch(factory -> factory.supports(new StepRunReport().setType(UserInteractionStepDefinition.TYPE))));
    }

    @Test
    void skipsScalarsAndAbsentFileValues() {
        StepRunReport report = new StepRunReport()
                .setOutputs(List.of(
                        new StringProperty("patientId", "123"),
                        new ByteArrayProperty("document", null)));
        ItemPlan<TestReport> root = new ItemPlan<>("TEST_REPORT", new TestReport(), TEST_REPORT_MARSHALLER);
        dissector.dissect(new StepOutputPlan(root, report, "http://dh", new TestFutureReferenceCallbackRegistry()));
        assertTrue(root.futureReferencePlans().isEmpty());
    }

    private static final class TestFutureReferenceCallbackRegistry implements FutureReferenceCallbackRegistry {

        private final Map<String, BiConsumer<String, String>> callbacks = new HashMap<>();

        public void registerCallback(String name, BiConsumer<String, String> callback) {
            callbacks.put(name, callback);
        }

        public void notifyResolved(String name, String identifier) {
            if (callbacks.containsKey(name)) {
                callbacks.get(name).accept(name, identifier);
            }
        }
    }
}
