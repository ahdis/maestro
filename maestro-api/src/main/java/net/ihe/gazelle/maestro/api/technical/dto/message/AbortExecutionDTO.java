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
import net.ihe.gazelle.maestro.api.business.message.AbortExecution;
import net.ihe.gazelle.oidc.common.technical.dto.SecuredMessageDTO;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Schema(
        name = "AbortExecution",
        description = "Message sent when execution is aborted."
)
@JsonTypeName(AbortExecutionDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "type",
        "maestroSessionId",
        "userId",
        "dateTime"
})
public class AbortExecutionDTO extends MessageDTO<AbortExecution> implements SecuredMessageDTO {

    @JsonIgnore
    public static final String TYPE = "ABORT_TEST_RUN";

    private final String authorization;

    public AbortExecutionDTO() {
        this(new AbortExecution(), "");
    }

    public AbortExecutionDTO(AbortExecution message) {
        this(message, "");
    }

    public AbortExecutionDTO(AbortExecution message, String authorization) {
        super(message);
        this.authorization = authorization;
    }

    @Schema(
            name = "maestroSessionId",
            description = "The id of the maestro execution session where this test aborted."
    )
    @JsonProperty("maestroSessionId")
    public String getMaestroSessionId() {
        return message.getSessionId();
    }

    public void setMaestroSessionId(String maestroSessionId) {
        message.setSessionId(maestroSessionId);
    }

    @Schema(
            name = "userId",
            description = "The id of the user who aborted the test."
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
            description = "The date time of abort."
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
    public Class<AbortExecution> getBusinessObjectClass() {
        return AbortExecution.class;
    }

    @Override
    public String getAuthorization() {
        return authorization;
    }
}
