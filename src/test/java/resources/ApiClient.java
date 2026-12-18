package resources;

import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import pojo.AuthResponse;
import pojo.Booking;
import pojo.CreateBookingResponse;

import static io.restassured.RestAssured.given;

/**
 * Thin service layer over Restful Booker. Step definitions use {@link #send} for the call under test,
 * and the helper methods to set up preconditions (token, existing booking) and to clean up test data.
 */
public class ApiClient {

    private final TestDataBuild data = new TestDataBuild();

    public Response send(APIResources resource, String method, RequestSpecification request) {
        Method httpMethod;
        try {
            httpMethod = Method.valueOf(method.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported HTTP method: " + method, e);
        }
        return request.when().request(httpMethod, resource.getResource()).then().extract().response();
    }

    /** POST /auth with the configured credentials and return the token. */
    public String generateToken() {
        Response response = given().spec(Utils.requestSpecification())
                .body(data.validAuthPayload())
                .when().post(APIResources.AuthAPI.getResource());
        AuthResponse auth = expectStatus(response, 200, "generate auth token").as(AuthResponse.class);
        if (auth.getToken() == null || auth.getToken().isBlank()) {
            throw new IllegalStateException("Auth token was not generated. Reason: " + auth.getReason());
        }
        return auth.getToken();
    }

    /** POST /booking and return the created booking. */
    public CreateBookingResponse createBooking(Booking booking) {
        Response response = given().spec(Utils.requestSpecification())
                .body(booking)
                .when().post(APIResources.CreateBookingAPI.getResource());
        return expectStatus(response, 200, "create booking").as(CreateBookingResponse.class);
    }

    /** DELETE /booking/{id}; returns the status code (201 when deleted). */
    public int deleteBooking(int bookingId, String token) {
        return given().spec(Utils.requestSpecification())
                .cookie("token", token)
                .pathParam("id", bookingId)
                .when().delete(APIResources.DeleteBookingAPI.getResource())
                .statusCode();
    }

    private static Response expectStatus(Response response, int expected, String action) {
        if (response.statusCode() != expected) {
            throw new IllegalStateException("Precondition failed: could not " + action + ". Expected HTTP "
                    + expected + " but got " + response.statusCode() + ": " + response.asString());
        }
        return response;
    }
}
