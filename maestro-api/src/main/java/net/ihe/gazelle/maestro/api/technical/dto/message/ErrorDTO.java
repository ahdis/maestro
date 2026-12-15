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
import net.ihe.gazelle.maestro.api.business.message.Error;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
        name = "Error",
        description = "Message sent when an error occurs."
)
@JsonTypeName(ErrorDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "type",
        "maestroSessionId",
        "errorMessage"
})
public class ErrorDTO extends MessageDTO<Error> {

    @JsonIgnore
    public static final String TYPE = "ERROR";

    public ErrorDTO() {
        this(new Error());
    }

    public ErrorDTO(Error message) {
        super(message);
    }

    @Schema(
            name = "maestroSessionId",
            description = "The id of the maestro execution session where this test run fails."
    )
    @JsonProperty("maestroSessionId")
    public String getMaestroSessionId() {
        return message.getSessionId();
    }

    public void setMaestroSessionId(String maestroSessionId) {
        message.setSessionId(maestroSessionId);
    }

    @Schema(
            name = "errorMessage",
            description = "The error message describing the failure."
    )
    @JsonProperty("errorMessage")
    public String getErrorMessage() {
        return message.getErrorMessage();
    }

    public void setErrorMessage(String errorMessage) {
        message.setErrorMessage(errorMessage);
    }

    @Override
    public Class<Error> getBusinessObjectClass() {
        return Error.class;
    }
}
