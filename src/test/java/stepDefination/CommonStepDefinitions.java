package stepDefination;

import context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import resources.APIResources;
import resources.ApiClient;
import resources.ConfigReader;
import resources.Utils;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.emptyString;

/** Generic steps that apply to any endpoint: sending requests and asserting on responses. */
public class CommonStepDefinitions {

    private final TestContext context;
    private final ApiClient apiClient;

    public CommonStepDefinitions(TestContext context, ApiClient apiClient) {
        this.context = context;
        this.apiClient = apiClient;
    }

    @Given("request header {string} is {string}")
    public void requestHeaderIs(String name, String value) {
        context.addHeader(name, value);
    }

    @Given("query parameter {string} is {string}")
    public void queryParameterIs(String name, String value) {
        context.addQueryParam(name, value);
    }

    @When("user calls {string} with {string} http request")
    public void userCallsWithHttpRequest(String resourceName, String method) {
        APIResources resource = APIResources.fromName(resourceName);
        Response response = apiClient.send(resource, method, buildRequest(resource));
        context.setResponse(response);
        trackBookingLifecycle(resource, response);
        context.resetRequest();
    }

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expected) {
        Response response = context.requireResponse();
        assertThat("Unexpected status code. Body: " + response.asString(), response.statusCode(), is(expected));
    }

    @Then("{string} in response body is {string}")
    public void inResponseBodyIs(String jsonPath, String expected) {
        Object actual = Utils.getJsonPath(context.requireResponse(), jsonPath);
        assertThat("Value at '" + jsonPath + "'", String.valueOf(actual), equalTo(expected));
    }

    @Then("{string} in response body should not be empty")
    public void inResponseBodyShouldNotBeEmpty(String jsonPath) {
        Object actual = Utils.getJsonPath(context.requireResponse(), jsonPath);
        assertThat("Value at '" + jsonPath + "'", actual, notNullValue());
        assertThat("Value at '" + jsonPath + "'", String.valueOf(actual), not(emptyString()));
    }

    @Then("the response body should be {string}")
    public void theResponseBodyShouldBe(String expected) {
        assertThat(context.requireResponse().asString().trim(), equalTo(expected));
    }

    @Then("the response should match JSON schema {string}")
    public void theResponseShouldMatchJsonSchema(String schemaPath) {
        context.requireResponse().then().assertThat().body(matchesJsonSchemaInClasspath(schemaPath));
    }

    @Then("the response time should be less than {long} ms")
    public void theResponseTimeShouldBeLessThan(long maxMillis) {
        assertThat("Response time (ms)", context.requireResponse().time(), lessThan(maxMillis));
    }

    @Then("the response header {string} should contain {string}")
    public void theResponseHeaderShouldContain(String header, String expected) {
        String actual = context.requireResponse().header(header);
        assertThat("Header '" + header + "'", actual, notNullValue());
        assertThat("Header '" + header + "'", actual, containsString(expected));
    }

    private RequestSpecification buildRequest(APIResources resource) {
        RequestSpecification request = given().spec(Utils.requestSpecification());

        if (resource.requiresBookingId()) {
            request.pathParam("id", context.requireBookingId());
        }
        if (context.getRequestBody() != null) {
            request.body(context.getRequestBody());
        }
        if (!context.getQueryParams().isEmpty()) {
            request.queryParams(context.getQueryParams());
        }
        context.getHeaders().forEach((name, value) -> {
            if (name.equalsIgnoreCase("Accept")) {
                request.accept(value);
            } else if (name.equalsIgnoreCase("Content-Type")) {
                request.contentType(value);
            } else {
                request.header(name, value);
            }
        });
        if (context.getToken() != null) {
            request.cookie("token", context.getToken());
        }
        if (context.isBasicAuth()) {
            request.auth().preemptive().basic(ConfigReader.get("auth.username"), ConfigReader.get("auth.password"));
        }
        return request;
    }

    /** Remembers bookings created by the scenario so the cleanup hook can delete them. */
    private void trackBookingLifecycle(APIResources resource, Response response) {
        if (resource == APIResources.CreateBookingAPI && response.statusCode() == 200) {
            Integer id = response.path("bookingid");
            if (id != null) {
                context.setBookingId(id);
                context.trackCreatedBooking(id);
            }
        } else if (resource == APIResources.DeleteBookingAPI && response.statusCode() == 201) {
            context.untrackBooking(context.requireBookingId());
        }
    }
}
