package stepDefination;

import context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import resources.ApiClient;
import resources.TestDataBuild;
import resources.Utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.not;

/** Steps for POST /auth and for choosing how later requests authenticate. */
public class AuthStepDefinitions {

    private final TestContext context;
    private final ApiClient apiClient;
    private final TestDataBuild data;

    public AuthStepDefinitions(TestContext context, ApiClient apiClient, TestDataBuild data) {
        this.context = context;
        this.apiClient = apiClient;
        this.data = data;
    }

    @Given("auth payload with valid credentials")
    public void authPayloadWithValidCredentials() {
        context.setRequestBody(data.validAuthPayload());
    }

    @Given("auth payload with username {string} and password {string}")
    public void authPayloadWithUsernameAndPassword(String username, String password) {
        context.setRequestBody(data.authPayload(username, password));
    }

    @Given("user is authenticated with a valid token")
    public void userIsAuthenticatedWithAValidToken() {
        context.setBasicAuth(false);
        context.setToken(apiClient.generateToken());
    }

    @Given("user is authenticated with basic auth")
    public void userIsAuthenticatedWithBasicAuth() {
        context.setToken(null);
        context.setBasicAuth(true);
    }

    @Given("user uses the token {string}")
    public void userUsesTheToken(String token) {
        context.setBasicAuth(false);
        context.setToken(token);
    }

    @Given("user is not authenticated")
    public void userIsNotAuthenticated() {
        context.setToken(null);
        context.setBasicAuth(false);
    }

    @Then("the auth token is generated and saved")
    public void theAuthTokenIsGeneratedAndSaved() {
        Object token = Utils.getJsonPath(context.requireResponse(), "token");
        assertThat("Auth token", token == null ? null : token.toString(), not(emptyOrNullString()));
        context.setToken(token.toString());
    }
}
