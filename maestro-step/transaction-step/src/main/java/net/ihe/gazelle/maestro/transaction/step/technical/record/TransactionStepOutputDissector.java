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

package net.ihe.gazelle.maestro.transaction.step.technical.record;

import net.ihe.gazelle.maestro.api.business.property.ByteArrayItemProperty;
import net.ihe.gazelle.maestro.api.business.property.ByteArrayProperty;
import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.spi.business.recording.StepOutputPlan;
import net.ihe.gazelle.maestro.spi.business.recording.StepOutputPlanDissector;
import net.ihe.gazelle.maestro.spi.business.recording.plan.AttachmentPlan;
import net.ihe.gazelle.maestro.spi.business.recording.plan.ReferencePlan;

/**
 * Dissector for transaction step output plans.
 */
public class TransactionStepOutputDissector implements StepOutputPlanDissector {

    // This relative path is fixed by the Datahouse attachment API contract.
    @SuppressWarnings("java:S1075")
    private static final String ATTACHMENTS_PATH = "/attachments/";

    /**
     * Default constructor.
     */
    public TransactionStepOutputDissector() {
        // Default constructor
    }

    /**
     * Dissects the supplied step output plan and registers attachment reference plans for inline byte array outputs.
     * If the plan or its step run report is absent, the method performs no action. Each non-reference
     * {@link ByteArrayProperty} output is converted into an attachment plan when possible, and the step report
     * is updated so matching outputs and inputs refer to the created attachment.
     *
     * @param transactionPlan the step output plan to inspect and update
     */
    @Override
    public void dissect(StepOutputPlan transactionPlan) {
        if (transactionPlan == null || transactionPlan.getStepRunReport() == null) {
            return;
        }
        for (Property output : transactionPlan.getStepRunReport().getOutputs()) {
            if (output instanceof ByteArrayProperty file && !file.isReference()) {
                String name = file.getName();
                ReferencePlan attachment = transactionAttachmentPlan(file, name);
                if (attachment == null) {
                    continue;
                }
                transactionPlan.addReferencePlan(attachment,
                        (report, _, attachmentId) -> {
                            StepOutputPlan.replaceOutput(name, _ -> transactionAttachmentReference(file, attachmentId), report);
                            report.setInputs(report.getInputs().stream().map(input ->
                                    name.equals(input.getName()) && input instanceof ByteArrayProperty
                                            ? transactionAttachmentReference(file, attachmentId) : input).toList());
                        });
            }
        }
    }

    /**
     * Creates an attachment reference plan for the supplied byte array property.
     * If the property already points to a persisted attachment under the attachments path, the existing
     * attachment identifier is reused. Otherwise, a new attachment plan is created from the inline byte
     * array value and file name. If the property has no inline value and no reusable attachment reference,
     * no reference plan is produced.
     *
     * @param file the byte array property to convert to an attachment reference plan
     * @param referenceName the logical name to assign to the created reference
     * @return the attachment reference plan, or {@code null} if no attachment can be created or reused
     */
    private ReferencePlan transactionAttachmentPlan(ByteArrayProperty file, String referenceName) {
        if (file instanceof ByteArrayItemProperty existing && existing.getReference() != null
                && existing.getReference().startsWith(ATTACHMENTS_PATH)) {
            String identifier = existing.getReference().substring(ATTACHMENTS_PATH.length());
            if (!identifier.isBlank()) {
                return ReferencePlan.forAttachmentId(referenceName, "BYTE_ARRAY", identifier);
            }
        }
        return file.getValue() == null ? null : ReferencePlan.forAttachment(referenceName,
                new AttachmentPlan("BYTE_ARRAY", file.getValue(), file.getFileName()));
    }

    /**
     * Creates a byte array item property that references an existing attachment.
     * The returned property copies the metadata from the supplied byte array property,
     * sets its reference to the attachment path for the specified attachment identifier,
     * and clears the inline byte array value.
     *
     * @param file the byte array property whose metadata is copied to the reference property
     * @param attachmentId the identifier of the attachment to reference
     * @return a byte array item property referencing the specified attachment
     */
    private ByteArrayItemProperty transactionAttachmentReference(ByteArrayProperty file, String attachmentId) {
        ByteArrayItemProperty reference = new ByteArrayItemProperty(file).setReference(ATTACHMENTS_PATH + attachmentId);
        reference.setValue(null);
        return reference;
    }

}
