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

package net.ihe.gazelle.maestro.api.technical.dto.step;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.property.BooleanProperty;
import net.ihe.gazelle.maestro.api.business.property.StringProperty;
import net.ihe.gazelle.maestro.api.business.property.SupportedInputsProperty;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.business.test.SupportedInput;
import net.ihe.gazelle.maestro.api.technical.dto.test.SupportedInputDTO;
import net.ihe.gazelle.modelmarshaller.technical.dto.SubTypingDTO;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Collections;
import java.util.List;

@Schema(
        name = "TransactionStep",
        description = "A Transaction Step is a manual step used ask the user to execute a transaction on his system."
)
@JsonTypeName(TransactionStepDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class TransactionStepDTO extends StepDTO {

    public static final String TYPE = "TRANSACTION";
    public static final String FROM = "from";
    public static final String TO = "to";
    public static final String TRANSACTION_ID = "transactionId";
    public static final String OPERATION_ID = "operationId";
    public static final String REQUEST = "request";
    public static final String RESPONSE = "response";
    public static final String TRANSACTION_INPUTS = "transactionInputs";
    public static final String IS_SECURED = "isSecured";

    public TransactionStepDTO() {
        super(new Step().setType(TYPE));
    }

    @SuppressWarnings("rawtypes")
    @JsonCreator
    public TransactionStepDTO(
            @JsonProperty(value = FROM, required = true)
            String from,
            @JsonProperty(value = TO, required = true)
            String to,
            @JsonProperty(value = TRANSACTION_ID, required = true)
            String transactionId,
            @JsonProperty(value = OPERATION_ID)
            String operationId,
            @JsonProperty(value = REQUEST, required = true)
            String request,
            @JsonProperty(value = RESPONSE)
            String response,
            @JsonProperty(value = TRANSACTION_INPUTS)
            List<SupportedInputDTO> transactionInputs,
            @JsonProperty(value = IS_SECURED, required = true)
            boolean isSecured

    ) {
        this();
        setFrom(from);
        setTo(to);
        setTransactionId(transactionId);
        if (operationId != null) {
            setOperationId(operationId);
        }
        setRequest(request);
        if (response != null) {
            setResponse(response);
        }
        if (transactionInputs != null) {
            setTransactionInputs(transactionInputs);
        }
        setIsSecured(isSecured);
    }

    public TransactionStepDTO(Step step) {
        super(step);
    }

    @Override
    public List<String> additionalPropertiesToIgnore() {
        return List.of(
                FROM, TO, TRANSACTION_ID, OPERATION_ID,
                REQUEST, RESPONSE, TRANSACTION_INPUTS, IS_SECURED
        );
    }

    @Schema(
            name = FROM,
            description = "The name of the system that send the transaction."
    )
    @JsonProperty(FROM)
    public String getFrom() {
        return step.getPropertyValue(FROM);
    }

    public void setFrom(String from) {
        step.addProperty(new StringProperty(FROM, from));
    }

    @Schema(
            name = TO,
            description = "The name of the system that receive the transaction."
    )
    @JsonProperty(TO)
    public String getTo() {
        return step.getPropertyValue(TO);
    }

    public void setTo(String to) {
        step.addProperty(new StringProperty(TO, to));
    }

    @Schema(
            name = TRANSACTION_ID,
            description = "The ID of the transaction to execute."
    )
    @JsonProperty(TRANSACTION_ID)
    public String getTransactionId() {
        return step.getPropertyValue(TRANSACTION_ID);
    }

    public void setTransactionId(String transactionId) {
        step.addProperty(new StringProperty(TRANSACTION_ID, transactionId));
    }

    @Schema(
            name = OPERATION_ID,
            description = "The ID of the operation to execute."
    )
    @JsonProperty(OPERATION_ID)
    public String getOperationId() {
        return step.getPropertyValue(OPERATION_ID);
    }

    public void setOperationId(String operationId) {
        step.addProperty(new StringProperty(OPERATION_ID, operationId));
    }

    @Schema(
            name = REQUEST,
            description = "The request that is sent in the transaction."
    )
    @JsonProperty(REQUEST)
    public String getRequest() {
        return step.getPropertyValue(REQUEST);
    }

    public void setRequest(String request) {
        step.addProperty(new StringProperty(REQUEST, request));
    }

    @Schema(
            name = RESPONSE,
            description = "The response that is received in the transaction."
    )
    @JsonProperty(RESPONSE)
    public String getResponse() {
        return step.getOptionalPropertyValue(RESPONSE);
    }

    public void setResponse(String response) {
        step.addProperty(new StringProperty(RESPONSE, response));
    }

    @SuppressWarnings("rawtypes")
    @Schema(
            name = TRANSACTION_INPUTS,
            description = "The inputs that are used in the transaction."
    )
    @JsonProperty(TRANSACTION_INPUTS)
    public List<SupportedInputDTO> getTransactionInputs() {
        List<SupportedInput> inputs = step.getOptionalPropertyValue(TRANSACTION_INPUTS);
        if (inputs != null) {
            return inputs.stream()
                    .map(SubTypingDTO::fromBusinessObject)
                    .map(SupportedInputDTO.class::cast)
                    .toList();
        }
        return Collections.emptyList();
    }

    @SuppressWarnings("rawtypes")
    public void setTransactionInputs(List<SupportedInputDTO> transactionInputs) {
        step.addProperty(
                new SupportedInputsProperty(
                        TRANSACTION_INPUTS,
                        transactionInputs.stream()
                                .map(SupportedInputDTO::getBusinessObject)
                                .toList()
                )
        );
    }

    @Schema(
            name = IS_SECURED,
            description = "Indicates if the transaction is secured."
    )
    @JsonProperty(IS_SECURED)
    public boolean getIsSecured() {
        return step.getOptionalPropertyValue(IS_SECURED);
    }

    public void setIsSecured(boolean isSecured) {
        step.addProperty(new BooleanProperty(IS_SECURED, isSecured));
    }
}
