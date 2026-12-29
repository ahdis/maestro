# User interaction Step

This step allows maestro to provide additional instructions and to ask for additional inputs to the user.

## How it Works

Using three inputs properties, `interactionTitle`, `message` and`interactionInputs`, 
the User interaction step is a blocking step that pauses the execution until the user complete what is asked by the step definition.

Possible results :
- `DONE`: The user completed the interaction on time.
- `INCONCLUSIVE`: An error occurred during the interaction, the user might have taken too much time to complete.
- `PASSED`: NOT POSSIBLE for this step.
- `FAILED`: NOT POSSIBLE for this step.

## Examples of JSON Test Runs

### Simple User interaction

```json
{
  "id": "Demo_User_Interaction_Inputs",
  "name": "Demo User Interaction Inputs",
  "steps": [
    {
      "name": "User interaction inputs test",
      "type": "USER_INTERACTION",
      "properties": [
        {
          "name": "interactionTitle",
          "value": "User interaction hello",
          "type": "STRING"
        },
        {
          "name": "message",
          "value": "Please say hello and click continue",
          "type": "STRING"
        },
        {
          "name": "interactionInputs",
          "type": "SUPPORTED_INPUTS",
          "value": [
            {
              "id": "text_input",
              "type": "TEXT",
              "label": "Hello input",
              "required": true,
              "description": "Test the text input for user interaction"
            }
          ]
        }
      ]
    }
  ]
}
```

### Simple User interaction + Validation step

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
      "name": "User interaction inputs test",
      "type": "USER_INTERACTION",
      "description": "Please upload evidence from step 1",
      "outputMappings": [
        "mCSD Request file:mCSD Request file"
      ],
      "properties": [
        {
          "name": "interactionTitle",
          "value": "User interaction inputs test",
          "type": "STRING"
        },
        {
          "name": "message",
          "value": "Please upload evidence from step 1",
          "type": "STRING"
        },
        {
          "name": "interactionInputs",
          "type": "SUPPORTED_INPUTS",
          "value": [
            {
              "id": "any_file_input",
              "type": "FILE",
              "label": "MCSD Request",
              "required": true,
              "description": "The MCSD request file that will be validated in step 2."
            }
          ]
        }
      ]
    },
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
    }
  ]
}
```