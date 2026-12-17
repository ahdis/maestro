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

package net.ihe.gazelle.maestro.userinteraction.step.technical.record;

import net.ihe.gazelle.maestro.api.business.property.ByteArrayItemProperty;
import net.ihe.gazelle.maestro.api.business.property.ByteArrayProperty;
import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.spi.business.recording.StepOutputPlan;
import net.ihe.gazelle.maestro.spi.business.recording.StepOutputPlanDissector;
import net.ihe.gazelle.maestro.spi.business.recording.plan.AttachmentPlan;
import net.ihe.gazelle.maestro.spi.business.recording.plan.ReferencePlan;


/**
 * Records uploaded files once and uses the same attachment in report inputs and outputs.
 */
public class UserInteractionStepOutputDissector implements StepOutputPlanDissector {

    // This relative path is fixed by the Datahouse attachment API contract.
    @SuppressWarnings("java:S1075")
    private static final String ATTACHMENTS_PATH = "/attachments/";

    /**
     * Default constructor.
     */
    public UserInteractionStepOutputDissector() {
        // Default constructor
    }

    /**
     * Inspects the step run report outputs for inline byte array files and registers attachment reference plans for them.
     * When an attachment is resolved, the matching output and any matching byte array input are replaced with attachment
     * references so the uploaded file is recorded once and reused by the report.
     *
     * @param plan the step output plan to dissect; ignored when {@code null} or when it has no step run report
     */
    @Override
    public void dissect(StepOutputPlan plan) {
        if (plan == null || plan.getStepRunReport() == null) {
            return;
        }
        for (Property output : plan.getStepRunReport().getOutputs()) {
            if (output instanceof ByteArrayProperty file && !file.isReference()) {
                String name = file.getName();
                ReferencePlan attachment = attachmentPlan(file, name);
                if (attachment == null) {
                    continue;
                }
                plan.addReferencePlan(attachment,
                        (report, _, attachmentId) -> {
                            StepOutputPlan.replaceOutput(name, _ -> attachmentReference(file, attachmentId), report);
                            report.setInputs(report.getInputs().stream().map(input ->
                                    name.equals(input.getName()) && input instanceof ByteArrayProperty
                                            ? attachmentReference(file, attachmentId) : input).toList());
                        });
            }
        }
    }

    /**
     * Builds an attachment reference plan for the specified byte array property.
     * If the property already references a persisted attachment, the returned plan targets that attachment identifier.
     * Otherwise, a new attachment plan is created from the inline byte content and file name.
     *
     * @param file the byte array property to convert to an attachment reference plan; must not be {@code null}
     * @param referenceName the name to assign to the generated reference
     * @return the attachment reference plan, or {@code null} when the property has no inline value and no usable existing attachment reference
     */
    private ReferencePlan attachmentPlan(ByteArrayProperty file, String referenceName) {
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
     * Creates a byte array item property that references a persisted attachment instead of carrying inline byte content.
     *
     * @param file the byte array property whose metadata is copied to the generated attachment reference; must not be {@code null}
     * @param attachmentId the identifier of the attachment to reference
     * @return a byte array item property with its reference set to the attachment path and its value cleared
     */
    private ByteArrayItemProperty attachmentReference(ByteArrayProperty file, String attachmentId) {
        ByteArrayItemProperty reference = new ByteArrayItemProperty(file).setReference(ATTACHMENTS_PATH + attachmentId);
        reference.setValue(null);
        return reference;
    }

}
