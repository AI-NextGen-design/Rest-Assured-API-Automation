package resources;

/**
 * Catalogue of Restful Booker endpoints. Feature files refer to an endpoint by its enum name,
 * e.g. {@code When user calls "CreateBookingAPI" with "POST" http request}.
 */
public enum APIResources {

    HealthCheckAPI("/ping"),
    AuthAPI("/auth"),
    GetBookingIdsAPI("/booking"),
    CreateBookingAPI("/booking"),
    GetBookingAPI("/booking/{id}"),
    UpdateBookingAPI("/booking/{id}"),
    PartialUpdateBookingAPI("/booking/{id}"),
    DeleteBookingAPI("/booking/{id}");

    private final String resource;

    APIResources(String resource) {
        this.resource = resource;
    }

    public String getResource() {
        return resource;
    }

    /** True when the path contains the {@code {id}} placeholder that must be filled with a booking id. */
    public boolean requiresBookingId() {
        return resource.contains("{id}");
    }

    public static APIResources fromName(String name) {
        try {
            return valueOf(name);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown API resource '" + name + "'. Valid values: "
                    + java.util.Arrays.toString(values()), e);
        }
    }
}
