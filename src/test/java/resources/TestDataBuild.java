package resources;

import net.datafaker.Faker;
import pojo.AuthRequest;
import pojo.Booking;
import pojo.BookingDates;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds request payloads. Values come either from feature-file data tables or from Faker.
 * Dates in data tables accept {@code yyyy-MM-dd} or relative tokens such as {@code today},
 * {@code today+7} and {@code today-3}.
 */
public class TestDataBuild {

    private static final Pattern RELATIVE_DATE = Pattern.compile("(?i)today\\s*([+-]\\s*\\d+)?");
    private static final List<String> ADDITIONAL_NEEDS =
            List.of("Breakfast", "Lunch", "Dinner", "Late checkout", "Airport transfer", "Extra bed");

    private final Faker faker = new Faker();

    public AuthRequest authPayload(String username, String password) {
        return new AuthRequest(username, password);
    }

    public AuthRequest validAuthPayload() {
        return authPayload(ConfigReader.get("auth.username"), ConfigReader.get("auth.password"));
    }

    /** A complete booking with random, realistic values. */
    public Booking randomBooking() {
        LocalDate checkin = LocalDate.now().plusDays(faker.number().numberBetween(1, 60));
        LocalDate checkout = checkin.plusDays(faker.number().numberBetween(1, 14));

        Booking booking = new Booking();
        booking.setFirstname(faker.name().firstName());
        booking.setLastname(faker.name().lastName());
        booking.setTotalprice(faker.number().numberBetween(50, 5000));
        booking.setDepositpaid(faker.bool().bool());
        booking.setBookingdates(new BookingDates(checkin.toString(), checkout.toString()));
        booking.setAdditionalneeds(ADDITIONAL_NEEDS.get(faker.number().numberBetween(0, ADDITIONAL_NEEDS.size())));
        return booking;
    }

    /** A complete booking: values from the table, random values for any field the table leaves out. */
    public Booking bookingFrom(Map<String, String> data) {
        return randomBooking().mergedWith(partialBookingFrom(data));
    }

    /** A booking containing only the fields present in the table (used for PATCH and invalid payloads). */
    public Booking partialBookingFrom(Map<String, String> data) {
        Booking booking = new Booking();
        BookingDates dates = new BookingDates();
        data.forEach((rawKey, rawValue) -> {
            String key = rawKey.trim().toLowerCase();
            String value = rawValue == null ? "" : rawValue.trim();
            switch (key) {
                case "firstname" -> booking.setFirstname(value);
                case "lastname" -> booking.setLastname(value);
                case "totalprice" -> booking.setTotalprice(Integer.parseInt(value));
                case "depositpaid" -> booking.setDepositpaid(Boolean.parseBoolean(value));
                case "checkin" -> dates.setCheckin(resolveDate(value));
                case "checkout" -> dates.setCheckout(resolveDate(value));
                case "additionalneeds" -> booking.setAdditionalneeds(value);
                default -> throw new IllegalArgumentException("Unknown booking field in data table: " + rawKey);
            }
        });
        if (dates.getCheckin() != null || dates.getCheckout() != null) {
            booking.setBookingdates(dates);
        }
        return booking;
    }

    static String resolveDate(String value) {
        Matcher matcher = RELATIVE_DATE.matcher(value);
        if (!matcher.matches()) {
            return value;
        }
        int offset = matcher.group(1) == null ? 0 : Integer.parseInt(matcher.group(1).replace(" ", ""));
        return LocalDate.now().plusDays(offset).toString();
    }
}
