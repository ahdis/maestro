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

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.message.TransactionCompleted;
import net.ihe.gazelle.maestro.api.technical.dto.property.PropertyDTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;
import net.ihe.gazelle.oidc.common.technical.dto.SecuredMessageDTO;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Schema(
        name = "TransactionCompleted",
        description = "Message sent when the transaction is completed."
)
@JsonTypeName(TransactionCompletedDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionCompletedDTO extends MessageDTO<TransactionCompleted> implements SecuredMessageDTO {

    @JsonIgnore
    public static final String TYPE = "TRANSACTION_COMPLETED";

    private final String authorization;

    public TransactionCompletedDTO() {
        this(new TransactionCompleted(), "");
    }

    public TransactionCompletedDTO(TransactionCompleted message, String authorization) {
        super(message);
        this.authorization = authorization;
    }

    @Schema(
            name = "maestroSessionId",
            description = "The id of the maestro execution session where this transaction is completed."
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

    @Schema(
            name = "inputs",
            description = "The inputs provided by the user."
    )
    @SuppressWarnings("rawtypes")
    @JsonProperty(value = "inputs")
    public List<PropertyDTO> getInputs() {
        return message.getInputs().stream()
                .map(SubTypingDTO::fromBusinessObject)
                .map(PropertyDTO.class::cast)
                .toList();
    }

    @SuppressWarnings("rawtypes")
    public void setInputs(List<PropertyDTO> inputs) {
        message.addInputs(
                inputs.stream()
                        .map(PropertyDTO::getBusinessObject)
                        .toList()
        );
    }

    @Override
    public Class<TransactionCompleted> getBusinessObjectClass() {
        return TransactionCompleted.class;
    }

    @Override
    public String getAuthorization() {
        return authorization;
    }
}
