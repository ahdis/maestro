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

package net.ihe.gazelle.itb.gateway.technical.client.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * ITB start request payload.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ItbStartRequest {

    private String system;
    private String actor;
    private List<String> testSuite;
    private List<String> testCase;
    private List<ItbInputMappingEntry> inputMapping;
    private Boolean waitForCompletion;
    private Long maximumWaitTime;

    /**
     * Default constructor.
     */
    public ItbStartRequest() {
        // Default constructor
    }

    /**
     * Copy constructor.
     *
     * @param source the source ItbStartRequest to copy
     */
    public ItbStartRequest(ItbStartRequest source) {
        if (source == null) {
            throw new IllegalArgumentException("Source ItbStartRequest cannot be null");
        }
        this.system = source.system;
        this.actor = source.actor;
        this.testSuite = source.testSuite == null ? null : new ArrayList<>(source.testSuite);
        this.testCase = source.testCase == null ? null : new ArrayList<>(source.testCase);
        this.inputMapping = source.inputMapping == null ? null : new ArrayList<>(source.inputMapping);
        this.waitForCompletion = source.waitForCompletion;
        this.maximumWaitTime = source.maximumWaitTime;
    }

    /**
     * Gets the system.
     *
     * @return the system
     */
    public String getSystem() {
        return system;
    }

    /**
     * Sets the system.
     *
     * @param system the system to set
     * @return the ItbStartRequest instance for method chaining
     */
    public ItbStartRequest setSystem(String system) {
        this.system = system;
        return this;
    }

    /**
     * Gets the actor.
     *
     * @return the actor
     */
    public String getActor() {
        return actor;
    }

    /**
     * Sets the actor.
     *
     * @param actor the actor to set
     * @return the ItbStartRequest instance for method chaining
     */
    public ItbStartRequest setActor(String actor) {
        this.actor = actor;
        return this;
    }

    /**
     * Gets the test suite.
     *
     * @return the test suite
     */
    public List<String> getTestSuite() {
        return testSuite;
    }

    /**
     * Sets the test suite.
     *
     * @param testSuite the test suite to set
     * @return the ItbStartRequest instance for method chaining
     */
    public ItbStartRequest setTestSuite(List<String> testSuite) {
        this.testSuite = testSuite;
        return this;
    }

    /**
     * Gets the test case.
     *
     * @return the test case
     */
    public List<String> getTestCase() {
        return testCase;
    }

    /**
     * Sets the test case.
     *
     * @param testCase the test case to set
     * @return the ItbStartRequest instance for method chaining
     */
    public ItbStartRequest setTestCase(List<String> testCase) {
        this.testCase = testCase;
        return this;
    }

    /**
     * Gets the input mappings defining the inputs to provide for the request, test suites, or test cases.
     *
     * @return the input mapping entries
     */
    public List<ItbInputMappingEntry> getInputMapping() {
        return inputMapping;
    }

    /**
     * Sets the input mappings defining the inputs to provide for the request, test suites, or test cases.
     *
     * @param inputMapping the input mapping entries to set
     * @return the ItbStartRequest instance for method chaining
     */
    public ItbStartRequest setInputMapping(List<ItbInputMappingEntry> inputMapping) {
        this.inputMapping = inputMapping;
        return this;
    }

    /**
     * Gets the flag indicating whether to wait for completion of the test execution.
     *
     * @return the flag indicating whether to wait for completion
     */
    public Boolean getWaitForCompletion() {
        return waitForCompletion;
    }

    /**
     * Sets the flag indicating whether to wait for completion of the test execution.
     *
     * @param waitForCompletion the flag indicating whether to wait for completion
     * @return the ItbStartRequest instance for method chaining
     */
    public ItbStartRequest setWaitForCompletion(Boolean waitForCompletion) {
        this.waitForCompletion = waitForCompletion;
        return this;
    }

    /**
     * Gets the maximum time to wait for completion of the test execution.
     *
     * @return the maximum wait time
     */
    public Long getMaximumWaitTime() {
        return maximumWaitTime;
    }

    /**
     * Sets the maximum time to wait for completion of the test execution.
     *
     * @param maximumWaitTime the maximum wait time
     * @return the ItbStartRequest instance for method chaining
     */
    public ItbStartRequest setMaximumWaitTime(Long maximumWaitTime) {
        this.maximumWaitTime = maximumWaitTime;
        return this;
    }
}
