package resources;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Shared helpers: the base request specification (base URI, JSON headers, timeouts,
 * request/response logging) and small JSON helpers.
 */
public final class Utils {

    private static RequestSpecification baseSpec;
    private static PrintStream logStream;

    private Utils() {
    }

    /** Base specification every request starts from. Built once and reused. */
    public static synchronized RequestSpecification requestSpecification() {
        if (baseSpec == null) {
            int timeout = ConfigReader.getInt("http.timeout.ms");
            RestAssuredConfig config = RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                    .setParam("http.connection.timeout", timeout)
                    .setParam("http.socket.timeout", timeout));

            baseSpec = new RequestSpecBuilder()
                    .setBaseUri(ConfigReader.get("baseUrl"))
                    .setContentType(ContentType.JSON)
                    .setAccept("application/json")
                    .setConfig(config)
                    .addFilter(RequestLoggingFilter.logRequestTo(logStream()))
                    .addFilter(ResponseLoggingFilter.logResponseTo(logStream()))
                    .build();
        }
        return baseSpec;
    }

    /** Writes a marker line to the API log, e.g. the name of the scenario being run. */
    public static void log(String message) {
        logStream().println(message);
    }

    public static Object getJsonPath(Response response, String key) {
        return new JsonPath(response.asString()).get(key);
    }

    private static synchronized PrintStream logStream() {
        if (logStream == null) {
            try {
                Path logFile = Path.of(ConfigReader.get("log.file"));
                if (logFile.getParent() != null) {
                    Files.createDirectories(logFile.getParent());
                }
                logStream = new PrintStream(new FileOutputStream(logFile.toFile(), true), true, StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException("Unable to open API log file", e);
            }
        }
        return logStream;
    }
}
