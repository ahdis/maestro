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

package net.ihe.gazelle.maestro.engine.business;

import net.ihe.gazelle.maestro.api.business.property.Property;
import net.ihe.gazelle.maestro.api.business.test.Test;
import net.ihe.gazelle.maestro.api.business.testreport.TestReport;
import net.ihe.gazelle.security.business.acl.AccessControlList;

import java.util.List;
import java.util.function.Supplier;

/**
 * Service to record a TestReport and all its references.
 */
public interface TestReportRecordingService {

    /**
     * Opens an isolated recording session for a test execution.
     *
     * @param definitions the test definitions used to resolve recorded execution data
     * @param acl supplies the access control list to apply to recorded artifacts
     * @param inputs supplies the execution input properties; ignored by the default implementation
     * @return the recording session for the execution
     */
    default ExecutionRecordingSession openSession(
            List<Test> definitions,
            Supplier<AccessControlList> acl,
            Supplier<List<Property>> inputs) {
        return openSession(definitions, acl);
    }

    /**
     * Opens an isolated recording session for a test execution.
     *
     * @param definitions the test definitions used to resolve recorded execution data
     * @param acl supplies the access control list to apply to recorded artifacts
     * @return the recording session for the execution
     */
    default ExecutionRecordingSession openSession(
            List<Test> definitions, Supplier<AccessControlList> acl) {
        return new FinalReportRecordingSession(this, definitions);
    }

    /**
     * Records a TestReport and its references without resolving producer output aliases.
     * Use this for historical reports whose original test definitions are unavailable.
     *
     * @param report the TestReport to record
     * @return the location of the recorded TestReport
     * @throws TestReportRecordingException if it can't record the TestReport
     */
    default String recordTestReport(TestReport report) {
        return recordTestReport(report, List.of());
    }

    /**
     * Records a TestReport and its references using the original test definitions to resolve producer output aliases.
     *
     * @param report the TestReport to record
     * @param testDefinitions the test definitions used to resolve producer output aliases
     * @return the location of the recorded TestReport
     * @throws TestReportRecordingException if it can't record the TestReport
     */
    String recordTestReport(TestReport report, List<Test> testDefinitions);
}
