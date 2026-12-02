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

/**
 * The verdict of a GITB {@code TestCaseOverviewReport} is its {@code <result>} element, wherever it stands among the
 * optional elements before it.
 */
class ItbReportingEnrichmentServiceTest {

   private final ItbReportingEnrichmentService service = new ItbReportingEnrichmentService(null);

   /** The shape of a report from a live ITB (1.30.2): {@code <sessionId>} comes before the times. */
   private static String liveReport(String result) {
      return """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <TestCaseOverviewReport xmlns="http://www.gitb.com/tr/v1/" xmlns:ns2="http://www.gitb.com/core/v1/" id="test-case-1">
                <metadata>
                    <ns2:name>Test case</ns2:name>
                </metadata>
                <sessionId>a8d4c7e2-0000-4000-8000-000000000001</sessionId>
                <startTime>2026-11-16T10:00:00.000+01:00</startTime>
                <endTime>2026-11-16T10:00:05.000+01:00</endTime>
                <result>%s</result>
                <message>Done.</message>
            </TestCaseOverviewReport>
            """.formatted(result);
   }

   @Test
   void liveReportWithSessionIdSuccess() {
      assertEquals(ItbResult.SUCCESS, service.parseResult(liveReport("SUCCESS")));
   }

   @Test
   void liveReportWithSessionIdFailure() {
      assertEquals(ItbResult.FAILURE, service.parseResult(liveReport("FAILURE")));
   }

   @Test
   void reportWithoutSessionId() {
      String report = liveReport("SUCCESS").replaceFirst("\\s*<sessionId>[^<]*</sessionId>", "");
      assertEquals(ItbResult.SUCCESS, service.parseResult(report));
   }

   @Test
   void resultWithNamespacePrefix() {
      String report = """
            <tr:TestCaseOverviewReport xmlns:tr="http://www.gitb.com/tr/v1/" id="test-case-1">
                <tr:startTime>2026-11-16T10:00:00.000+01:00</tr:startTime>
                <tr:result>FAILURE</tr:result>
            </tr:TestCaseOverviewReport>
            """;
      assertEquals(ItbResult.FAILURE, service.parseResult(report));
   }

   @Test
   void unknownResultIsUndefined() {
      assertEquals(ItbResult.UNDEFINED, service.parseResult(liveReport("UNDEFINED")));
   }

   @Test
   void missingResultIsRefused() {
      String report = liveReport("SUCCESS").replaceFirst("\\s*<result>[^<]*</result>", "");
      assertThrows(CatchItbReportServiceException.class, () -> service.parseResult(report));
   }

   @Test
   void emptyResultIsRefused() {
      assertThrows(CatchItbReportServiceException.class, () -> service.parseResult(liveReport("")));
   }

   @Test
   void blankReportIsUndefined() {
      assertEquals(ItbResult.UNDEFINED, service.parseResult(" "));
   }
}
