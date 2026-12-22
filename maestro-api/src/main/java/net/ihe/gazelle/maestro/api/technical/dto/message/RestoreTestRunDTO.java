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
import net.ihe.gazelle.maestro.api.business.message.RestoreTestRun;
import net.ihe.gazelle.maestro.api.technical.dto.testrun.TestRunDTO;
import net.ihe.gazelle.oidc.common.technical.dto.SecuredMessageDTO;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Schema(
        name = "RestoreTestRun",
        description = "Message sent when to restore test run."
)
@JsonTypeName(RestoreTestRunDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "type",
        "maestroSessionId",
        "lastFinishedStepName",
        "expirationTimestamp",
        "testRun"
})
public class RestoreTestRunDTO extends MessageDTO<RestoreTestRun> implements SecuredMessageDTO {

    @JsonIgnore
    public static final String TYPE = "RESTORE_TEST_RUN";

    private final String authorization;

    public RestoreTestRunDTO() {
        this(new RestoreTestRun(), "");
    }

    public RestoreTestRunDTO(RestoreTestRun message) {
        this(message, "");
    }

    public RestoreTestRunDTO(RestoreTestRun message, String authorization) {
        super(message);
        this.authorization = authorization;
    }

    @Schema(
            name = "maestroSessionId",
            description = "The id of the maestro execution session where this test run is restored."
    )
    @JsonProperty("maestroSessionId")
    public String getMaestroSessionId() {
        return message.getSessionId();
    }

    public void setMaestroSessionId(String maestroSessionId) {
        message.setSessionId(maestroSessionId);
    }

    @Schema(
            name = "lastFinishedStepName",
            description = "The name of the last step finished before restoring."
    )
    @JsonProperty("lastFinishedStepName")
    public String getLastFinishedStepName() {
        return message.getLastFinishedStepName();
    }

    public void setLastFinishedStepName(String lastFinishedStepName) {
        message.setLastFinishedStepName(lastFinishedStepName);
    }

    @Schema(
            name = "expirationTimestamp",
            description = "The dateTime of the test run to restore."
    )
    @JsonProperty("expirationTimestamp")
    public String getDateTime() {
        if (message.getExpirationTimestamp() != null) {
            return ZonedDateTime
                    .ofInstant(message.getExpirationTimestamp(), ZoneId.systemDefault())
                    .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } else {
            return null;
        }
    }

    public void setDateTime(String expirationTimestamp) {
        if (expirationTimestamp != null) {
            message.setExpirationTimestamp(
                    Instant.from(ZonedDateTime.parse(expirationTimestamp, DateTimeFormatter.ISO_OFFSET_DATE_TIME))
            );
        }
    }

    @Schema(
            name = "testRun",
            description = "The test run to restore."
    )
    @JsonProperty("testRun")
    public TestRunDTO getTestRun() {
        return new TestRunDTO(message.getTestRun());
    }

    public void setTestRun(TestRunDTO testRun) {
        message.setTestRun(testRun.getBusinessObject());
    }

    @Override
    public Class<RestoreTestRun> getBusinessObjectClass() {
        return RestoreTestRun.class;
    }

    @Override
    public String getAuthorization() {
        return authorization;
    }
}
