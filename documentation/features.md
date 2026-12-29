# Features Maestro 1.0.0

## Description

Maestro is an Engine for execution of automated step from a test.
When we receive a request following the syntax described bellow, Maestro will start its execution sequentially.
When a step execution end, it looks for next step in step list.
If we are at the last step from step list, it goes for next testRun.
If we are at the last testRun, Maestro build a testReport containing testRun Report and step report.
At the end of execution, Maestro return a TestReport containing sub report.

## Input data

The current REST API exposes `POST /v1/test/run` to run a test and `POST /v1/test-suite/run` to run a test suite.
See [Interfaces](interface.md) for the API base path and the ITB callback endpoint.

The test run endpoint consumes a JSON object following this syntax:

```json
{
  "testRunId": "validation-run",
  "test": {
    "id": "validation-test",
    "name": "Validation example",
    "steps": [
      {
        "id": "validation-step",
        "name": "Validate input",
        "type": "VALIDATION",
        "properties": [
          { "name": "validationService", "type": "STRING", "value": "Matchbox" },
          { "name": "validationProfile", "type": "STRING", "value": "sample-profile" },
          { "name": "contentToValidate", "type": "BYTE_ARRAY", "value": "${inputFile1}" }
        ]
      }
    ]
  },
  "inputs": [
    { "name": "inputFile1", "type": "BYTE_ARRAY", "value": "PHJvb3Q+T0s8L3Jvb3Q+" }
  ]
}
```
Each TestRun contains at least one step.
Each step has a unique name, a step type and a property list (empty or not) depending on step definition.
Each TestRun contains a list (empty or not) of input
Entries from properties list and input list contains 3 field :

- name : name of the property/input
- value : the value of the property or a reference to an entry of inputs
- type : type of the property (string when it's a reference)
- Property types supported by the current API include `STRING`, `INTEGER`, `BOOLEAN`, `FLOAT`, `DATE`, `BYTE_ARRAY`,
  `BYTE_ARRAY_ITEM`, `LINK`, `STRING_LIST`, and `SUPPORTED_INPUTS`.

A reference is a string field following this syntax : ${INPUT_NAME}. An entry from inputs list will contains INPUT_NAME as name.

### Implemented step types

Step types are identifiers in the `type` field of each test step. Inputs listed below are property names; their
types and any service-specific requirements are described by each step definition and deployment configuration.

| Type | Purpose | Inputs |
| --- | --- | --- |
| `VALIDATION` | Sends content to a configured validation service and returns its report. | `validationService`, `validationProfile`, optional `contentToValidate` (file content; profiles can define their own inputs). |
| `ITB` | Starts a test case on an external ITB platform. | `testCase`, `actorID`, `systemID`; optional `executionMode` (`ASYNC` or `SYNC`) and `itbPayloadMode` (`FLAT` or `USER_INPUT_MAP`); other properties are passed as business inputs. |
| `SIMULATION` | Executes a sequence on a simulation service. | `simulationService`, `sequenceId`; sequence parameters may be additional properties. |
| `ASSERT_EQUALS` | Checks that two string values are equal. | `expected`, `actual`. |
| `ASSERT_CONTAINS` | Checks that `actual` contains `expected` as a substring. | `expected`, `actual`. |
| `USER_INTERACTION` | Displays a message and waits for user acknowledgment. | `interactionTitle`, `message`; optional `interactionInputs` can define values collected from the user. |
| `GRADING` | Collects a user's grading decisions against criteria. | Optional `criteria`; grading results are returned as outputs, with an optional `note`. |
| `TRANSACTION` | Presents transaction details and collects the configured transaction inputs from a user. | `from`, `to`, `transactionId`, `request`, `isSecured`; optional `operationId`, `response`, `transactionInputs`. |

The `USER_INTERACTION`, `GRADING`, and `TRANSACTION` steps are manual and may wait up to the step's `timeout`.
Their result depends on the user's completion. `ASSERT_EQUALS` and `ASSERT_CONTAINS` compare string properties;
they do not call an external service.

### Inputs

When we send data to Maestro, we can store it in TestRun inputs instead of step's properties. 
That way, inputs can be access at different step in the same TestRun.

Reference in step's properties should be string type, but referenced input type must be the same as expected in step.

## Reports

In all Test Report, date shall be to format ISO_8601 : "yyyy-MM-dd'T'HH:mm:ss.SSSX"
The returned report is produced in JSON format
The root contains :
- A report version
- A unique identifier UUID
- The date when it was generated
- The overall result of the execution (PASSED_WITH_WARNINGS, PASSED, FAILED, INCONCLUSIVE)
- The list of unexpected errors if any
- Test counters containing the number of total test runs, passed test runs, 
failed test runs, inconclusive test runs, and number of unexpected errors.
- The report can either contain a list of sub reports or a list of test run reports
  - Sub reports are used for multiple execution aggregation
  - Test run reports are mainly used for describing the result of the test run list received as input
- Each test run report contains :
  - A unique id
  - The date when is was run
  - The overall result of the test run (PASSED_WITH_WARNINGS, PASSED, FAILED, INCONCLUSIVE)
  - The list of unexpected errors if any
  - The list of step run reports
    - Each step run reports contains :
      - A unique identifier
      - The step type (ex : VALIDATION)
      - The step result (PASSED_WITH_WARNINGS, PASSED, FAILED, DONE, SKIPPED, INCONCLUSIVE)
      - The list if outputs returned by the step execution (validation report from validation report API)
      - The list of unexpected errors if any

### Report Result computation

#### Step run result
- If there is if at least one unexpected error, the result is INCONCLUSIVE
- If no unexpected error, the step run result is computed from the result of the validation report inside the list of outputs

#### WARNING
There is a slight difference between Step possible Result (PASSED_WITH_WARNINGS, PASSED, FAILED, INCONCLUSIVE, DONE, SKIPPED) and Test possible Result (PASSED_WITH_WARNINGS, PASSED, FAILED, INCONCLUSIVE).
This is because a Step in the Maestro context can end with an output report that does not contain any PASSED or FAILED global result.
For example a step that does not trigger validation service but only some task that doesn't return any report. 
These steps, when finished, will have a DONE status to tell that it has been done without any problem.
The Step Result DONE status is not taken in account in the Test Result computation except all Steps in Test are with DONE status.
In that case, as described below, the Test Result will be set to INCONCLUSIVE as we cannot conclude to a PASSED or FAILED Result.

#### Test run result
- If there are no step is the Test run, the test run Result is INCONCLUSIVE
- If there is if at least one unexpected error, the test run Result is INCONCLUSIVE
- If there is at least one step run with Result INCONCLUSIVE, the test run Result is INCONCLUSIVE
- If all step run Result are DONE, the test run Result is INCONCLUSIVE
- If no unexpected error, and 0 step run Result to DONE/INCONCLUSIVE
  - If at least one step run Result is FAILED, the test run Result is FAILED
  - If no error, 0 INCONCLUSIVE, 0 FAILED, and at least 1 PASSED, the test run Result is PASSED

#### Test report result
- If there are no test run is the Test report, the test report Result is INCONCLUSIVE
- If there is if at least one unexpected error, the test report Result is INCONCLUSIVE
- If there is at least one test run with Result INCONCLUSIVE, the test report Result is INCONCLUSIVE
- If there is at least one sub report with Result INCONCLUSIVE, the test report Result is INCONCLUSIVE
- If no unexpected error, and 0 test run Result to INCONCLUSIVE
  - If at least one test run Result is FAILED, the test report Result is FAILED
  - If at least one sub report Result is FAILED, the test report Result is FAILED
  - If no error, 0 INCONCLUSIVE, 0 FAILED, and at least 1 PASSED, the test report Result is PASSED

#### Sub report
The result of each sub report is computed following the Test report result rules.


