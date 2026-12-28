# Interfaces

Maestro exposes REST endpoints for executing tests and test suites. With the default local context path, the API is
available under `http://localhost:8150/maestro`; deployments may use another base URL.

## REST API

- `POST /v1/test/run` starts a test run.
- `POST /v1/test-suite/run` starts a test suite run.
- `POST /itb/report` receives asynchronous ITB execution reports.

Test execution endpoints accept JSON requests and require a bearer token in protected deployments. See the OpenAPI
document at `/openapi` (and Swagger UI at `/swagger-ui`) for request schemas, parameters, and response details.

Individual ITB steps support `executionMode=ASYNC` (the default, completed through the callback) or `SYNC` (waits for
the ITB result within the step timeout). See the [README ITB examples](../README.md#itb-section).
