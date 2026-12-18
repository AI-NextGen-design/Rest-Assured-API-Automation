package context;

import io.restassured.response.Response;
import pojo.Booking;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * State shared by all step-definition classes within one scenario.
 * PicoContainer creates a fresh instance per scenario and injects it into every step class and hook.
 *
 * <p>Request-scoped fields (body, query parameters, headers) are cleared after each call, so one
 * scenario can chain several requests. Authentication, the current booking id and the expected
 * booking state carry over between calls.
 */
public class TestContext {

    // --- request being prepared ---
    private Object requestBody;
    private final Map<String, Object> queryParams = new LinkedHashMap<>();
    private final Map<String, String> headers = new LinkedHashMap<>();

    // --- authentication ---
    private String token;
    private boolean basicAuth;

    // --- booking under test ---
    private Integer bookingId;
    private Booking expectedBooking;
    private final Set<Integer> createdBookingIds = new LinkedHashSet<>();

    // --- last call ---
    private Response response;

    public void resetRequest() {
        requestBody = null;
        queryParams.clear();
        headers.clear();
    }

    public Object getRequestBody() {
        return requestBody;
    }

    public void setRequestBody(Object requestBody) {
        this.requestBody = requestBody;
    }

    public Map<String, Object> getQueryParams() {
        return queryParams;
    }

    public void addQueryParam(String name, Object value) {
        queryParams.put(name, value);
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void addHeader(String name, String value) {
        headers.put(name, value);
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public boolean isBasicAuth() {
        return basicAuth;
    }

    public void setBasicAuth(boolean basicAuth) {
        this.basicAuth = basicAuth;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public int requireBookingId() {
        if (bookingId == null) {
            throw new IllegalStateException("No booking id in context. Create a booking or set a booking id first.");
        }
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public Booking getExpectedBooking() {
        return expectedBooking;
    }

    public Booking requireExpectedBooking() {
        if (expectedBooking == null) {
            throw new IllegalStateException("No expected booking in context. Build a booking payload or create a booking first.");
        }
        return expectedBooking;
    }

    public void setExpectedBooking(Booking expectedBooking) {
        this.expectedBooking = expectedBooking;
    }

    /** Bookings created during the scenario; the {@code @After} hook deletes whatever is left. */
    public Set<Integer> getCreatedBookingIds() {
        return createdBookingIds;
    }

    public void trackCreatedBooking(int id) {
        createdBookingIds.add(id);
    }

    public void untrackBooking(int id) {
        createdBookingIds.remove(id);
    }

    public Response getResponse() {
        return response;
    }

    public Response requireResponse() {
        if (response == null) {
            throw new IllegalStateException("No API response in context. Call an API first.");
        }
        return response;
    }

    public void setResponse(Response response) {
        this.response = response;
    }
}
