package io.github.carsxe;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.io.JsonEOFException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.sun.net.httpserver.HttpExchange;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.ConnectException;
import java.net.ProtocolException;
import java.net.ServerSocket;
import java.net.SocketException;
import java.net.URLDecoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** No error may show the API key or the request URL. */
public class ApiKeyLeakTest {
    // Every form of these keys, raw or encoded, contains MARKER.
    private static final String MARKER = "fakekey";
    private static final List<String> KEYS = List.of("fakekey123", "fakekey 1+2/3&4=5#6%é");

    private interface Call {
        Object run(CarsXE client) throws Exception;
    }

    private static final Call GET = client -> client.recalls(Map.of("vin", "VIN"));
    private static final Call GET_V1 = client -> client.marketvalueV1(Map.of("vin", "VIN"));
    private static final Call POST = client -> client.watchlistTest(Map.of("vin", "VIN"));
    private static final Call DELETE = client -> client.watchlistUnregister(Map.of("vins", List.of("VIN")));
    private static final Call TEXT = client -> client.recallsBatchDownload(Map.of("batchId", "b1"));
    private static final List<Call> JSON_CALLS = List.of(GET, GET_V1, POST, DELETE);
    private static final List<Call> ALL_CALLS = List.of(GET, GET_V1, POST, DELETE, TEXT);

    private interface Handler {
        /** @param key the API key from the request, decoded */
        void handle(HttpExchange exchange, String key) throws IOException;
    }

    private static LocalApi server(Handler handler) throws IOException {
        return new LocalApi(exchange -> {
            exchange.getRequestBody().readAllBytes();
            String query = exchange.getRequestURI().getRawQuery();
            String key = query == null ? "" : query.replaceAll("(?:^|.*&)key=([^&]*).*", "$1");
            handler.handle(exchange, URLDecoder.decode(key, StandardCharsets.UTF_8));
        });
    }

    private static void assertHidden(String baseUrl, Class<? extends Exception> type, List<Call> calls) {
        for (String key : KEYS) {
            for (Call call : calls) {
                Exception error = assertThrows(type, () -> call.run(LocalApi.client(key, baseUrl)));
                assertEquals("the type stays the same", type, error.getClass());
                // The stack trace also prints causes and suppressed errors.
                StringWriter trace = new StringWriter();
                error.printStackTrace(new PrintWriter(trace));
                String text = (error.getMessage() + error + trace).toLowerCase(Locale.ROOT);
                assertFalse(text, text.contains(MARKER));
                assertFalse(text, text.contains("key="));
                assertFalse(text, text.contains("://"));
                assertNull(error.getCause());
            }
        }
    }

    private static void assertHidden(Handler handler, Class<? extends Exception> type, List<Call> calls)
            throws IOException {
        try (LocalApi api = server(handler)) {
            assertHidden(api.url, type, calls);
        }
    }

    private static Handler redirect(String location) {
        return (exchange, key) -> {
            // Only the simple key is valid as a host name.
            exchange.getResponseHeaders().set("Location", location.replace("KEY", "fakekey123"));
            LocalApi.respond(exchange, 302, "");
        };
    }

    @Test
    public void connectionRefused() throws Exception {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        assertHidden("http://127.0.0.1:" + port, ConnectException.class, ALL_CALLS);
    }

    @Test
    public void connectionClosedWithoutAResponse() throws Exception {
        assertHidden((exchange, key) -> exchange.close(), SocketException.class, ALL_CALLS);
    }

    @Test
    public void unauthorizedJsonIsReturned() throws Exception {
        try (LocalApi api = server((exchange, key) -> LocalApi.respond(exchange, 401, "{\"error\":\"Unauthorized\"}"))) {
            for (Call call : JSON_CALLS) {
                assertEquals(Map.of("error", "Unauthorized"), call.run(LocalApi.client(KEYS.get(0), api.url)));
            }
        }
    }

    @Test
    public void unauthorizedWithoutJson() throws Exception {
        assertHidden((exchange, key) -> LocalApi.respond(exchange, 401, key + " is not valid"),
                JsonParseException.class, JSON_CALLS);
        assertHidden((exchange, key) -> LocalApi.respond(exchange, 401, ""),
                MismatchedInputException.class, JSON_CALLS);
    }

    @Test
    public void invalidJsonThatRepeatsTheKey() throws Exception {
        assertHidden((exchange, key) -> LocalApi.respond(exchange, 200, key), JsonParseException.class, JSON_CALLS);
        assertHidden((exchange, key) -> LocalApi.respond(exchange, 200, "{\"" + key + "\":"),
                JsonEOFException.class, JSON_CALLS);
        assertHidden((exchange, key) -> LocalApi.respond(exchange, 200, "\"" + key + "\""),
                MismatchedInputException.class, JSON_CALLS);
    }

    @Test
    public void redirectToABadUrl() throws Exception {
        // Java hides its own error here, so the SDK reads an empty response.
        assertHidden(redirect("http://example.com:KEY/"), MismatchedInputException.class, JSON_CALLS);
    }

    @Test
    public void redirectToAnUnknownHost() throws Exception {
        assertHidden(redirect("http://KEY.invalid/"), UnknownHostException.class, ALL_CALLS);
    }

    @Test
    public void redirectLoop() throws Exception {
        assertHidden(redirect("/v1/recalls?key=KEY"), ProtocolException.class, ALL_CALLS);
    }

    @Test
    public void redirectToAPageThatShowsTheKey() throws Exception {
        assertHidden((exchange, key) -> {
            if (exchange.getRequestURI().getPath().startsWith("/html/")) {
                LocalApi.respond(exchange, 200, exchange.getRequestURI().getPath());
            } else {
                exchange.getResponseHeaders().set("Location", "/html/fakekey123");
                LocalApi.respond(exchange, 302, "");
            }
        }, JsonParseException.class, JSON_CALLS);
    }

    @Test
    public void redirectThatJavaDoesNotFollow() throws Exception {
        assertHidden(redirect("https://example.com/KEY"), MismatchedInputException.class, JSON_CALLS);
    }
}
