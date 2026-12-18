package pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Objects;

/**
 * Booking resource used as request body (POST /booking, PUT/PATCH /booking/{id})
 * and as response body (GET/PUT/PATCH /booking/{id}).
 * Wrapper types are used so that unset fields are omitted from PATCH payloads.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Booking {

    private String firstname;
    private String lastname;
    private Integer totalprice;
    private Boolean depositpaid;
    private BookingDates bookingdates;
    private String additionalneeds;

    public Booking() {
    }

    /** Copy constructor, used to build the expected state after a partial update. */
    public Booking(Booking other) {
        this.firstname = other.firstname;
        this.lastname = other.lastname;
        this.totalprice = other.totalprice;
        this.depositpaid = other.depositpaid;
        this.bookingdates = other.bookingdates == null ? null
                : new BookingDates(other.bookingdates.getCheckin(), other.bookingdates.getCheckout());
        this.additionalneeds = other.additionalneeds;
    }

    /** Returns a copy of this booking with every non-null field of {@code patch} applied on top. */
    public Booking mergedWith(Booking patch) {
        Booking merged = new Booking(this);
        if (patch.firstname != null) merged.firstname = patch.firstname;
        if (patch.lastname != null) merged.lastname = patch.lastname;
        if (patch.totalprice != null) merged.totalprice = patch.totalprice;
        if (patch.depositpaid != null) merged.depositpaid = patch.depositpaid;
        if (patch.additionalneeds != null) merged.additionalneeds = patch.additionalneeds;
        if (patch.bookingdates != null) {
            BookingDates dates = merged.bookingdates == null ? new BookingDates() : merged.bookingdates;
            if (patch.bookingdates.getCheckin() != null) dates.setCheckin(patch.bookingdates.getCheckin());
            if (patch.bookingdates.getCheckout() != null) dates.setCheckout(patch.bookingdates.getCheckout());
            merged.bookingdates = dates;
        }
        return merged;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public Integer getTotalprice() {
        return totalprice;
    }

    public void setTotalprice(Integer totalprice) {
        this.totalprice = totalprice;
    }

    public Boolean getDepositpaid() {
        return depositpaid;
    }

    public void setDepositpaid(Boolean depositpaid) {
        this.depositpaid = depositpaid;
    }

    public BookingDates getBookingdates() {
        return bookingdates;
    }

    public void setBookingdates(BookingDates bookingdates) {
        this.bookingdates = bookingdates;
    }

    public String getAdditionalneeds() {
        return additionalneeds;
    }

    public void setAdditionalneeds(String additionalneeds) {
        this.additionalneeds = additionalneeds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking that)) return false;
        return Objects.equals(firstname, that.firstname)
                && Objects.equals(lastname, that.lastname)
                && Objects.equals(totalprice, that.totalprice)
                && Objects.equals(depositpaid, that.depositpaid)
                && Objects.equals(bookingdates, that.bookingdates)
                && Objects.equals(additionalneeds, that.additionalneeds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstname, lastname, totalprice, depositpaid, bookingdates, additionalneeds);
    }

    @Override
    public String toString() {
        return "Booking{firstname='" + firstname + "', lastname='" + lastname + "', totalprice=" + totalprice
                + ", depositpaid=" + depositpaid + ", bookingdates=" + bookingdates
                + ", additionalneeds='" + additionalneeds + "'}";
    }
}
