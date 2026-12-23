# Grading Step

This step takes place at the end of all test cases that are GradingMethod SELF_ASSESSED or MONITORED.

## How it Works

Using one input property, `criteria`,
the Grading step is a blocking step that pauses the execution until the user assess all the acceptance criterion defined in the step
The user shall also give a final grading result for the whole test run execution. This mark the test run as finished.
The user can also provide a note to explain why the test run is considered as passed or failed.

Possible results :
- `DONE`: NOT POSSIBLE for this step.
- `INCONCLUSIVE`: NOT POSSIBLE for this step.
- `PASSED`: If all the acceptance criterion are passed, and the user/monitor consider the test as successful. 
A note explaining why is eventually accessible via the output property `note`.
- `FAILED`: If the user/monitor consider the test as failed for any reason.
A note explaining why is eventually accessible via the output property `note`.

## Examples of JSON Test Runs

### Simple User interaction

```json
{
  "id": "Grading_step",
  "name": "Grading step",
  "steps": [
    {
      "name": "Final Grading",
      "type": "GRADING",
      "description": "The purpose of this step is to provide the final grading for this test.",
      "properties": [
        {
          "name": "criteria",
          "value": [
            "Check A",
            "Check B"
          ],
          "type": "STRING_LIST"
        }
      ]
    }
  ]
}
```

### Simple Validation step + Grading step

```json
{
  "id": "Demo_User_Interaction_Inputs",
  "name": "Demo User Interaction Inputs",
  "tags": [
    "VALIDATION",
    "USER_INTERACTION"
  ],
  "supportedInputs": [
    {
      "id": "mCSD Request file",
      "type": "FILE",
      "label": "mCSD Request",
      "required": true
    }
  ],
  "steps": [
    {
      "name": "Checking mCSD request",
      "type": "VALIDATION",
      "properties": [
        {
          "name": "validationService",
          "type": "STRING",
          "value": "Matchbox"
        },
        {
          "name": "validationProfile",
          "type": "STRING",
          "value": "http://fhir.ch/ig/ch-epr-fhir/StructureDefinition/CH.mCSD.PractitionerRole"
        },
        {
          "name": "contentToValidate",
          "type": "BYTE_ARRAY",
          "value": "${mCSD Request file}"
        }
      ]
    },
    {
      "name": "Final Grading",
      "type": "GRADING",
      "description": "The purpose of this step is to provide the final grading for this test.",
      "properties": [
        {
          "name": "criteria",
          "value": [
            "Check A",
            "Check B"
          ],
          "type": "STRING_LIST"
        }
      ]
    }
  ]
}
```