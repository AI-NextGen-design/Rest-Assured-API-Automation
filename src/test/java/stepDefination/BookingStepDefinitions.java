package stepDefination;

import context.TestContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import pojo.Booking;
import pojo.CreateBookingResponse;
import resources.ApiClient;
import resources.TestDataBuild;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;

/** Booking-specific steps: payloads, preconditions and booking assertions. */
public class BookingStepDefinitions {

    /** An id far above anything the demo server hands out. */
    private static final int NON_EXISTENT_BOOKING_ID = 999_999_999;

    private final TestContext context;
    private final ApiClient apiClient;
    private final TestDataBuild data;

    public BookingStepDefinitions(TestContext context, ApiClient apiClient, TestDataBuild data) {
        this.context = context;
        this.apiClient = apiClient;
        this.data = data;
    }

    // ---------- payloads ----------

    @Given("a booking payload with random details")
    public void aBookingPayloadWithRandomDetails() {
        useFullPayload(data.randomBooking());
    }

    @Given("a booking payload with the following details:")
    public void aBookingPayloadWithTheFollowingDetails(DataTable table) {
        useFullPayload(data.bookingFrom(table.asMap(String.class, String.class)));
    }

    /** Only the listed fields are sent: used for PATCH and for deliberately incomplete payloads. */
    @Given("a partial booking payload with the following details:")
    public void aPartialBookingPayloadWithTheFollowingDetails(DataTable table) {
        Booking patch = data.partialBookingFrom(table.asMap(String.class, String.class));
        context.setRequestBody(patch);
        Booking current = context.getExpectedBooking();
        context.setExpectedBooking(current == null ? null : current.mergedWith(patch));
    }

    // ---------- preconditions ----------

    @Given("an existing booking")
    public void anExistingBooking() {
        createPreconditionBooking(data.randomBooking());
    }

    @Given("an existing booking with the following details:")
    public void anExistingBookingWithTheFollowingDetails(DataTable table) {
        createPreconditionBooking(data.bookingFrom(table.asMap(String.class, String.class)));
    }

    @Given("a booking id that does not exist")
    public void aBookingIdThatDoesNotExist() {
        context.setBookingId(NON_EXISTENT_BOOKING_ID);
    }

    @Given("the booking search is filtered by the existing booking's name")
    public void theBookingSearchIsFilteredByTheExistingBookingsName() {
        Booking expected = context.requireExpectedBooking();
        context.addQueryParam("firstname", expected.getFirstname());
        context.addQueryParam("lastname", expected.getLastname());
    }

    @Given("the booking search is filtered by the existing booking's dates")
    public void theBookingSearchIsFilteredByTheExistingBookingsDates() {
        Booking expected = context.requireExpectedBooking();
        context.addQueryParam("checkin", expected.getBookingdates().getCheckin());
        context.addQueryParam("checkout", expected.getBookingdates().getCheckout());
    }

    // ---------- assertions ----------

    /**
     * Compares the booking in the last response with the expected state. Works for POST /booking
     * (booking nested under "booking") and GET/PUT/PATCH /booking/{id} (booking at the root).
     */
    @Then("the booking in the response should match the expected booking")
    public void theBookingInTheResponseShouldMatchTheExpectedBooking() {
        Response response = context.requireResponse();
        Booking actual = response.path("bookingid") != null
                ? response.as(CreateBookingResponse.class).getBooking()
                : response.as(Booking.class);
        assertThat("Booking in response", actual, equalTo(context.requireExpectedBooking()));
    }

    @Then("the booking id list should contain the current booking")
    public void theBookingIdListShouldContainTheCurrentBooking() {
        List<Integer> ids = context.requireResponse().jsonPath().getList("bookingid", Integer.class);
        assertThat("Booking ids", ids, hasItem(context.requireBookingId()));
    }

    @Then("the booking id list should not be empty")
    public void theBookingIdListShouldNotBeEmpty() {
        List<Integer> ids = context.requireResponse().jsonPath().getList("bookingid", Integer.class);
        assertThat("Booking ids", ids, not(empty()));
    }

    private void useFullPayload(Booking booking) {
        context.setRequestBody(booking);
        context.setExpectedBooking(booking);
    }

    private void createPreconditionBooking(Booking booking) {
        CreateBookingResponse created = apiClient.createBooking(booking);
        context.setBookingId(created.getBookingid());
        context.setExpectedBooking(booking);
        context.trackCreatedBooking(created.getBookingid());
    }
}
