package pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Response of POST /auth: {"token": "..."} on success, {"reason": "Bad credentials"} on failure. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthResponse {

    private String token;
    private String reason;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
