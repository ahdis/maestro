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

package net.ihe.gazelle.maestro.interpreter.technical.step;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.interpreter.business.steps.Transaction;

@JsonTypeName(Transaction.TYPE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionDTO extends AbstractStepDTO<Transaction> {

    public TransactionDTO() {
        super(new Transaction());
    }

    public TransactionDTO(Transaction transaction) {
        super(transaction);
    }

    @JsonProperty(value = "from")
    public String getFrom() {
        return instruction.getFrom();
    }

    public void setFrom(String from) {
        instruction.setFrom(from);
    }

    @JsonProperty(value = "to")
    public String getTo() {
        return instruction.getTo();
    }

    public void setTo(String to) {
        instruction.setTo(to);
    }

    @JsonProperty(value = "transactionId")
    public String getTransactionId() {
        return instruction.getTransactionId();
    }

    public void setTransactionId(String transactionId) {
        instruction.setTransactionId(transactionId);
    }

    @JsonProperty(value = "operationId")
    public String getOperationId() {
        return instruction.getOperationId();
    }

    public void setOperationId(String operationId) {
        instruction.setOperationId(operationId);
    }

    @JsonProperty(value = "request")
    public String getRequest() {
        return instruction.getRequest();
    }

    public void setRequest(String request) {
        instruction.setRequest(request);
    }

    @JsonProperty(value = "response")
    public String getResponse() {
        return instruction.getResponse();
    }

    public void setResponse(String response) {
        instruction.setResponse(response);
    }

    @JsonProperty(value = "isSecured")
    public boolean isSecured() {
        return instruction.isSecured();
    }

    public void setSecured(boolean secured) {
        instruction.setSecured(secured);
    }

    @Override
    public Class<Transaction> getBusinessObjectClass() {
        return Transaction.class;
    }
}
