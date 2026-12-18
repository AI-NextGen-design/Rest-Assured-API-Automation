package stepDefination;

import context.TestContext;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;
import resources.ApiClient;
import resources.Utils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Scenario lifecycle: marks each scenario in the API log, attaches every response to the
 * Cucumber report, and deletes any booking the scenario created but did not delete itself.
 */
public class Hooks {

    private final TestContext context;
    private final ApiClient apiClient;
    private Response lastAttached;

    public Hooks(TestContext context, ApiClient apiClient) {
        this.context = context;
        this.apiClient = apiClient;
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        Utils.log(System.lineSeparator() + "========== Scenario: " + scenario.getName()
                + " " + scenario.getSourceTagNames() + " ==========");
    }

    @AfterStep
    public void attachResponse(Scenario scenario) {
        Response response = context.getResponse();
        if (response != null && response != lastAttached) {
            lastAttached = response;
            String contentType = response.contentType() != null && response.contentType().contains("json")
                    ? "application/json" : "text/plain";
            String name = "Response HTTP " + response.statusCode() + " (" + response.time() + " ms)";
            scenario.attach(response.asString().getBytes(StandardCharsets.UTF_8), contentType, name);
        }
    }

    @After
    public void cleanUpTestData(Scenario scenario) {
        if (context.getCreatedBookingIds().isEmpty()) {
            return;
        }
        try {
            String token = apiClient.generateToken();
            for (Integer id : new ArrayList<>(context.getCreatedBookingIds())) {
                int status = apiClient.deleteBooking(id, token);
                scenario.log("Cleanup: DELETE /booking/" + id + " -> HTTP " + status);
            }
        } catch (RuntimeException e) {
            // Cleanup must never hide the real scenario result.
            scenario.log("Cleanup failed: " + e.getMessage());
        }
    }
}
