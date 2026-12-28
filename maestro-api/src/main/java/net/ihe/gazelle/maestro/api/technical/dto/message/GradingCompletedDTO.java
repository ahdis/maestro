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

package net.ihe.gazelle.maestro.api.technical.dto.message;

import com.fasterxml.jackson.annotation.*;
import net.ihe.gazelle.maestro.api.business.message.GradingCompleted;
import net.ihe.gazelle.maestro.api.business.message.GradingResult;
import net.ihe.gazelle.maestro.api.technical.dto.report.GradingCriterionDTO;
import net.ihe.gazelle.oidc.common.technical.dto.SecuredMessageDTO;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Schema(
        name = "GradingCompleted",
        description = "Message sent when the grading is completed."
)
@JsonTypeName(GradingCompletedDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "type",
        "maestroSessionId",
        "result",
        "gradingCriteria",
        "note"
})
public class GradingCompletedDTO extends MessageDTO<GradingCompleted> implements SecuredMessageDTO {

    @JsonIgnore
    public static final String TYPE = "GRADING_COMPLETED";

    private final String authorization;

    public GradingCompletedDTO() {
        this(new GradingCompleted(), "");
    }

    public GradingCompletedDTO(GradingCompleted message, String authorization) {
        super(message);
        this.authorization = authorization;
    }

    @Schema(
            name = "maestroSessionId",
            description = "The id of the maestro execution session where this test is grading."
    )
    @JsonProperty("maestroSessionId")
    public String getMaestroSessionId() {
        return message.getSessionId();
    }

    public void setMaestroSessionId(String maestroSessionId) {
        message.setSessionId(maestroSessionId);
    }

    @Schema(
            name = "result",
            description = "The result of the grading.",
            enumeration = {
                    GradingResult.RESULT_REQUEST_EVIDENCE,
                    GradingResult.RESULT_PASSED_WITH_WARNINGS,
                    GradingResult.RESULT_PASSED,
                    GradingResult.RESULT_FAILED
            }
    )
    @JsonProperty("result")
    public String getResult() {
        return message.getResult().name();
    }

    public void setResult(String result) {
        message.setResult(GradingResult.valueOf(result));
    }

    @Schema(
            name = "gradingCriteria",
            description = "The list of acceptance criterion associated to this test."
    )
    @JsonProperty("gradingCriteria")
    public List<GradingCriterionDTO> getCriteriaReport() {
        return message.getGradingCriteria()
                .stream()
                .map(GradingCriterionDTO::new)
                .toList();
    }

    public void setCriteriaReport(List<GradingCriterionDTO> criteriaReport) {
        message.setGradingCriteria(
                criteriaReport.stream()
                        .map(GradingCriterionDTO::getBusinessObject)
                        .toList()
        );
    }

    @Schema(
            name = "note",
            description = "The note associated with the grading."
    )
    @JsonProperty("note")
    public String getNote() {
        return message.getNote();
    }

    public void setNote(String note) {
        message.setNote(note);
    }

    @Schema(
            name = "userId",
            description = "The id of the user who assessed the criterion."
    )
    @JsonProperty("userId")
    public String getUserId() {
        return message.getUserId();
    }

    public void setUserId(String userId) {
        message.setUserId(userId);
    }

    @Schema(
            name = "dateTime",
            description = "The date time of the criterion assessment."
    )
    @JsonProperty("dateTime")
    public String getDateTime() {
        if (message.getDateTime() != null) {
            return ZonedDateTime.ofInstant(message.getDateTime(), ZoneId.systemDefault())
                    .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } else {
            return null;
        }
    }

    public void setDateTime(String dateTime) {
        if (dateTime != null) {
            message.setDateTime(
                    Instant.from(ZonedDateTime.parse(dateTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME))
            );
        }
    }

    @Override
    public Class<GradingCompleted> getBusinessObjectClass() {
        return GradingCompleted.class;
    }

    @Override
    public String getAuthorization() {
        return authorization;
    }
}
