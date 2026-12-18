# RestAPIAutomation – Restful Booker

BDD API test framework (RestAssured 6 + Cucumber 7 + TestNG) for the
[Restful Booker](https://restful-booker.herokuapp.com/apidoc/index.html) demo API.

## Architecture

```
Feature files (Gherkin)          what to test, in business language
        │
Step definitions                 glue: Given / When / Then
  ├─ CommonStepDefinitions       send any request, generic assertions (status, body, schema, time)
  ├─ AuthStepDefinitions         token / basic auth / no auth
  ├─ BookingStepDefinitions      booking payloads, preconditions, booking assertions
  └─ Hooks                       log scenario name, attach responses to report, delete test data
        │   (PicoContainer injects one TestContext per scenario into every class)
        │
Support layer
  ├─ TestContext                 shared state: request being built, token, booking id, expected booking, last response
  ├─ ApiClient                   service layer: send(), generateToken(), createBooking(), deleteBooking()
  ├─ APIResources                endpoint catalogue (enum)
  ├─ TestDataBuild               payloads from data tables or Faker; date tokens like today+7
  ├─ Utils                       base RequestSpecification (base URI, JSON headers, timeouts, logging)
  └─ ConfigReader                global.properties, overridable by -D or environment variables
        │
POJOs (src/main/java/pojo)       Booking, BookingDates, CreateBookingResponse, AuthRequest, AuthResponse
        │
RestAssured ──HTTP──► https://restful-booker.herokuapp.com
```

## Folder structure

```
src/main/java/pojo/                     request / response models
src/test/java/
  cucumberOptions/TestRunner.java       TestNG Cucumber runner
  stepDefination/                       step definitions + Hooks
  resources/                            APIResources, ApiClient, ConfigReader, TestDataBuild, Utils
  context/TestContext.java              scenario-scoped shared state
src/test/resources/
  global.properties                     base URL, credentials, timeout, log file
  features/                             healthCheck, auth, bookingCrud, bookingNegative, bookingEndToEnd
  schemas/                              JSON schemas for response contract checks
```

## Coverage

| Feature | Endpoint(s) | Scenarios |
|---|---|---|
| healthCheck | GET /ping | service is up, response time |
| auth | POST /auth | valid token + schema; invalid credentials (outline) |
| bookingCrud | /booking, /booking/{id} | create (outline + random), list ids, filter by name, get by id, PUT with token and basic auth, PATCH, DELETE |
| bookingNegative | /booking/{id} | 403 without/with invalid token, 404 unknown id, 418 bad Accept header, 500 incomplete payload |
| bookingEndToEnd | all | auth → create → get → search → PUT → PATCH → get → delete → 404 |

## Running

```bash
mvn clean verify                                        # everything + HTML report
mvn clean verify -Dcucumber.filter.tags="@smoke"        # smoke only
mvn clean verify -Dcucumber.filter.tags="@e2e"          # end-to-end lifecycle
mvn clean verify -Dcucumber.filter.tags="@regression and not @negative"
mvn clean verify -DbaseUrl=http://localhost:3001        # another environment (or BASE_URL env var)
```

Tags: `@smoke`, `@regression`, `@e2e`, `@booking`, `@auth`, `@negative`, `@healthcheck`. `@ignore` is excluded by default.

`mvn test` runs the scenarios without the rich report; `mvn verify` also builds the report and fails the build if any scenario failed.

## Reports and logs

| Output | Path |
|---|---|
| Rich HTML report (masterthought) | `target/cucumber-html-reports/overview-features.html` |
| Cucumber HTML report | `target/cucumber-reports/cucumber.html` |
| Cucumber JSON / JUnit XML (for CI) | `target/cucumber-reports/cucumber.json`, `cucumber.xml` |
| Allure results (after `mvn verify`) | `target/allure-results` |
| Allure HTML report (`mvn allure:report`) | `target/site/allure-maven-plugin/index.html` |
| Full request/response log | `target/logs/api-logging.log` |

Every response is attached to its step in the Cucumber reports.

## Azure Pipelines

`azure-pipelines.yml` runs the suite on `ubuntu-latest` with JDK 17 for pushes and PRs to `main`/`master`.

Steps: `mvn verify` (tests + cucumber report), `mvn allure:report` (also when tests fail), then publish results.

- **Tests tab:** JUnit XML from `target/cucumber-reports/*.xml`.
- **Allure Report tab:** needs the Allure Report extension from the Visual Studio Marketplace installed in your organization (Organization settings → Extensions). Without it the `PublishAllureReport@1` step fails; delete that step to rely on the artifacts only.
- **Artifacts:** `allure-report`, `allure-results`, `cucumber-html-report`.
- **Tag filter:** the `tags` runtime parameter (default `not @ignore`), e.g. `@smoke` when queuing a run.

Setup: Pipelines → New pipeline → Existing Azure Pipelines YAML file → `/azure-pipelines.yml`.

View the Allure report by serving the downloaded `allure-report` artifact over HTTP (it will not render from `file://`), for example `python3 -m http.server` inside that folder.

## Adding a test

1. Add the endpoint to `APIResources` if it is new.
2. Write the scenario in a `.feature` file, reusing existing steps: `When user calls "<Resource>" with "<METHOD>" http request`.
3. Add a step only for new behaviour, in the step class for that area. Share data through `TestContext`.

## Notes on Restful Booker

- The public instance resets its data about every 10 minutes and is shared by everyone, so tests create their own data and never rely on fixed booking ids.
- Bookings created by a scenario are deleted by the `@After` hook.
- The API requires `Accept: application/json` exactly; anything else gets `418 I'm a Teapot`.
- `maven-cucumber-reporting` is pinned to 5.8.0 because 5.8.1 and later require Maven 4.
