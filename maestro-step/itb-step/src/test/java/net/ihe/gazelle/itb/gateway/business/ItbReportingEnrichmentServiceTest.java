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

package net.ihe.gazelle.itb.gateway.business;

import net.ihe.gazelle.itb.gateway.business.reporting.ItbResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ItbReportingEnrichmentServiceTest {

    @Test
    void readsTheOverviewVerdictAfterEndTime() {
        String report = """
              <TestCaseOverviewReport xmlns="http://www.gitb.com/tr/v1/">
                <metadata/>
                <sessionId>example</sessionId>
                <startTime>2026-12-07T15:00:00Z</startTime>
                <endTime>2026-12-07T15:00:01Z</endTime>
                <result>SUCCESS</result>
                <steps><step><report><result>FAILURE</result></report></step></steps>
              </TestCaseOverviewReport>
              """;
        assertEquals(ItbResult.SUCCESS, ItbReportingEnrichmentService.parseResult(report));
    }

    @Test
    void readsTheVerdictFromACompactPrefixedReport() {
        String report = """
              <r:TestCaseOverviewReport xmlns:r="http://www.gitb.com/tr/v1/"><r:result>FAILURE</r:result></r:TestCaseOverviewReport>
              """;
        assertEquals(ItbResult.FAILURE, ItbReportingEnrichmentService.parseResult(report));
    }

    @Test
    void ignoresStepResultsWhenTheOverviewVerdictIsMissing() {
        String report = """
              <TestCaseOverviewReport xmlns="http://www.gitb.com/tr/v1/">
                <steps><step><report><result>SUCCESS</result></report></step></steps>
              </TestCaseOverviewReport>
              """;
        assertThrows(CatchItbReportServiceException.class, () -> ItbReportingEnrichmentService.parseResult(report));
    }
}
