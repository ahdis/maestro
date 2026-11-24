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

package net.ihe.gazelle.maestro.interpreter.business.steps;

import net.ihe.gazelle.maestro.api.business.testreport.StepResult;
import net.ihe.gazelle.maestro.api.business.testreport.StepRunReport;
import net.ihe.gazelle.maestro.interpreter.business.MaestroSession;

import java.util.Objects;

public class Transaction extends Step {

    public static final String TYPE = "TRANSACTION";

    private String from;
    private String to;
    private String transactionId;
    private String operationId;
    private String request;
    private String response;
    private boolean isSecured = false;

    @Override
    public StepRunReport execute(MaestroSession session) {
        session.onStepRunStarted(name + " " + TYPE);
        session.onStepRunFinished("Executed transaction: "
                + "\n" + "From: " + from
                + "\n" + "To: " + to
                + "\n" + "Transaction ID: " + transactionId
                + "\n" + "Operation ID: " + operationId
                + "\n" + "Request: " + request
                + "\n" + "Response: " + response
                + "\n" + "Is Secured: " + isSecured);
        return new StepRunReport()
                .setStepName(name)
                .setType(TYPE)
                .setResult(StepResult.DONE);
    }

    public String getFrom() {
        return from;
    }

    public Transaction setFrom(String from) {
        this.from = from;
        return this;
    }

    public String getTo() {
        return to;
    }

    public Transaction setTo(String to) {
        this.to = to;
        return this;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Transaction setTransactionId(String transactionId) {
        this.transactionId = transactionId;
        return this;
    }

    public String getOperationId() {
        return operationId;
    }

    public Transaction setOperationId(String operationId) {
        this.operationId = operationId;
        return this;
    }

    public String getRequest() {
        return request;
    }

    public Transaction setRequest(String request) {
        this.request = request;
        return this;
    }

    public String getResponse() {
        return response;
    }

    public Transaction setResponse(String response) {
        this.response = response;
        return this;
    }

    public boolean isSecured() {
        return isSecured;
    }

    public Transaction setSecured(boolean secured) {
        isSecured = secured;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Transaction that)) return false;
        if (!super.equals(o)) return false;
        return isSecured == that.isSecured
                && Objects.equals(from, that.from)
                && Objects.equals(to, that.to)
                && Objects.equals(transactionId, that.transactionId)
                && Objects.equals(operationId, that.operationId)
                && Objects.equals(request, that.request)
                && Objects.equals(response, that.response);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), from, to, transactionId, operationId, request, response, isSecured);
    }
}
