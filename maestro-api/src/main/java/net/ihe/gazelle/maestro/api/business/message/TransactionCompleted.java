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

package net.ihe.gazelle.maestro.api.business.message;

import net.ihe.gazelle.maestro.api.business.property.Property;

import java.io.Serial;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a message indicating that a transaction has been completed.
 */
public class TransactionCompleted implements Message {

    @Serial
    private static final long serialVersionUID = -1051108398334131753L;

    /**
     * The session id of the execution
     */
    private String sessionId;

    /**
     * The inputs provided by the user
     */
    private final List<Property> inputs;

    /**
     * The id of the user who graded the test
     */
    private String userId;

    /**
     * The date time of the grading
     */
    private Instant dateTime;

    /**
     * Default constructor
     */
    public TransactionCompleted() {
        this(null);
    }

    /**
     * Constructs a new TransactionCompleted object with the specified session ID.
     *
     * @param sessionId the session ID to associate with the completed transaction
     */
    public TransactionCompleted(String sessionId) {
        this.sessionId = sessionId;
        this.inputs = new ArrayList<>();
    }

    /**
     * Retrieves the session ID associated with the completed transaction.
     *
     * @return the session ID as a string, or null if no session ID is set.
     */
    public String getSessionId() {
        return sessionId;
    }

    /**
     * Sets the session ID associated with the completed transaction.
     *
     * @param sessionId the session ID to set
     * @return the TransactionCompleted object, for method chaining
     */
    public TransactionCompleted setSessionId(String sessionId) {
        this.sessionId = sessionId;
        return this;
    }

    /**
     * Retrieves the inputs provided for the completed transaction.
     *
     * @return a new list containing the input properties
     */
    public List<Property> getInputs() {
        return new ArrayList<>(inputs);
    }

    /**
     * Adds a user-provided input to the list of inputs associated with this completed interaction.
     *
     * @param input the property representing the user-provided input to add
     * @return the current instance for method chaining
     */
    public TransactionCompleted addInput(Property input) {
        this.inputs.add(input);
        return this;
    }

    /**
     * Adds a list of user-provided inputs to the current list of inputs associated with
     * this completed interaction.
     *
     * @param inputs the list of {@code Property} instances representing the user-provided
     *               inputs to be added. Must not be null.
     * @return the current instance of {@code TransactionCompleted} for method chaining.
     */
    public TransactionCompleted addInputs(List<Property> inputs) {
        this.inputs.addAll(inputs);
        return this;
    }

    /**
     * Retrieves the ID of the user who graded the test.
     *
     * @return the user ID as a string, or null if no user ID is set.
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Sets the ID of the user who graded the test.
     *
     * @param userId the user ID to set
     * @return the TransactionCompleted object, for method chaining
     */
    public TransactionCompleted setUserId(String userId) {
        this.userId = userId;
        return this;
    }

    /**
     * Retrieves the date and time when the transaction was completed.
     *
     * @return the completion date and time, or null if no date and time is set
     */
    public Instant getDateTime() {
        return dateTime;
    }

    /**
     * Sets the date and time when the transaction was completed.
     *
     * @param dateTime the completion date and time
     * @return the TransactionCompleted object, for method chaining
     */
    public TransactionCompleted setDateTime(Instant dateTime) {
        this.dateTime = dateTime;
        return this;
    }
}
