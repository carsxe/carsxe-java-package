package io.github.carsxe;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Checks the request that each method sends. */
public class EndpointsTest {
    private static final String KEY = "test key+/&=#%41é";
    private static final String ENCODED_KEY = "test+key%2B%2F%26%3D%23%2541%C3%A9";
    private static final Map<String, Object> LOAN =
            Map.of("vin", "VIN", "mileage", 42000, "zip", "01234", "loan_term_months", 48);

    private LocalApi api;
    private CarsXE client;

    private volatile int requests;
    private volatile String method;
    private volatile String path;
    private volatile String rawQuery;
    private volatile String contentType;
    private volatile String body;

    private interface Call {
        Map<String, Object> run() throws Exception;
    }

    @Before
    public void start() throws Exception {
        api = new LocalApi(exchange -> {
            requests++;
            method = exchange.getRequestMethod();
            path = exchange.getRequestURI().getPath();
            rawQuery = exchange.getRequestURI().getRawQuery();
            contentType = exchange.getRequestHeaders().getFirst("Content-Type");
            body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            LocalApi.respond(exchange, 200, "{\"success\":true}");
        });
        client = LocalApi.client(KEY, api.url);
    }

    @After
    public void stop() {
        api.close();
    }

    private void assertRequest(String method, String path, Map<String, String> params, Call call) throws Exception {
        requests = 0;
        assertEquals(Map.of("success", true), call.run());
        assertEquals(1, requests);
        assertEquals(method, this.method);
        assertEquals(path, this.path);

        Map<String, String> query = new HashMap<>();
        for (String pair : rawQuery.split("&")) {
            String[] parts = pair.split("=", 2);
            assertNull(query.put(decode(parts[0]), decode(parts[1])));
        }
        Map<String, String> expected = new HashMap<>(params);
        expected.put("key", KEY);
        expected.put("source", "java");
        assertEquals(expected, query);
    }

    private void assertGet(String path, Map<String, String> params, Call call) throws Exception {
        assertRequest("GET", path, params, call);
        assertEquals("", body);
    }

    private void assertBody(String method, String path, Map<String, ?> expected, Call call) throws Exception {
        assertRequest(method, path, Map.of(), call);
        assertEquals("application/json", contentType);
        assertEquals(expected, new ObjectMapper().readValue(body, Map.class));
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static void assertMissing(String name, Call call) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, call::run);
        assertEquals("Missing required parameter: " + name, error.getMessage());
    }

    private interface MapCall {
        Map<String, Object> run(Map<String, Object> params) throws Exception;
    }

    /** Leaves out each parameter in turn, then sets it to null. */
    private void assertRequired(MapCall call, String... names) {
        requests = 0;
        assertMissing(names[0], () -> call.run(null));
        for (String name : names) {
            Map<String, Object> params = new HashMap<>();
            for (String other : names) {
                params.put(other, "1");
            }
            params.remove(name);
            assertMissing(name, () -> call.run(params));
            params.put(name, null);
            assertMissing(name, () -> call.run(params));
        }
        assertEquals("nothing is sent", 0, requests);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Map<String, String> strings(Map params) {
        return params;
    }

    @Test
    public void marketvalue() throws Exception {
        Map<String, String> params = Map.of("vin", "VIN", "state", "CA");
        assertGet("/v2/marketvalue", params, () -> client.marketvalue(params));
    }

    @Test
    public void marketvalueV1() throws Exception {
        assertGet("/marketvalue", Map.of("vin", "VIN"), () -> client.marketvalueV1(Map.of("vin", "VIN")));
        // The API can answer with JSON when XML was requested. It ignores the case of format.
        for (String format : List.of("json", "xml", "XML")) {
            Map<String, String> params = Map.of("vin", "VIN", "format", format);
            assertGet("/marketvalue", params, () -> client.marketvalueV1(params));
        }
        assertRequired(p -> client.marketvalueV1(strings(p)), "vin");
    }

    @Test
    public void recallsCampaigns() throws Exception {
        Map<String, String> params = Map.of("make", "land rover", "code", "37M2");
        assertGet("/v1/recalls-campaigns", params, () -> client.recallsCampaigns(params));
        assertRequired(p -> client.recallsCampaigns(strings(p)), "make", "code");
    }

    @Test
    public void recallsCampaignsBulk() throws Exception {
        Map<String, Object> params = Map.of("make", "volkswagen", "codes", List.of("37M2", "24TT"));
        assertBody("POST", "/v1/recalls-campaigns/bulk", params, () -> client.recallsCampaignsBulk(params));
        assertRequired(client::recallsCampaignsBulk, "make", "codes");
    }

    @Test
    public void vehicleDimensions() throws Exception {
        for (Map<String, String> params : List.of(
                Map.of("vin", "VIN"),
                Map.of("plate", "7XER187", "state", "CA"),
                Map.of("year", "2023", "make", "Toyota", "model", "Camry", "trim", "LE"))) {
            assertGet("/v1/vehicle/dimensions", params, () -> client.vehicleDimensions(params));
        }
    }

    @Test
    public void vehicleClassify() throws Exception {
        String imageUrl = "https://example.com/plate.jpg?a=\"1\"&b=2";
        assertBody("POST", "/v1/vehicle/classify", Map.of("upload_url", imageUrl),
                () -> client.vehicleClassify(imageUrl));
        assertMissing("imageUrl", () -> client.vehicleClassify(null));
    }

    @Test
    public void vehicleTco() throws Exception {
        Map<String, String> params = Map.of("vin", "VIN", "zip", "01234", "annual_miles", "12000", "years", "3");
        assertGet("/v1/vehicle/tco", params, () -> client.vehicleTco(params));
        assertRequired(p -> client.vehicleTco(strings(p)), "vin", "zip", "annual_miles");
    }

    @Test
    public void collateralScore() throws Exception {
        assertBody("POST", "/v1/vehicle/collateral-score", LOAN, () -> client.collateralScore(LOAN));
        assertRequired(client::collateralScore, "vin", "mileage", "zip");
    }

    @Test
    public void collateralScoreBatchSubmit() throws Exception {
        Map<String, Object> params = Map.of("vehicles", List.of(LOAN), "webhook_url", "https://example.com/hook");
        assertBody("POST", "/v1/vehicle/collateral-score/batch", params,
                () -> client.collateralScoreBatchSubmit(params));
        assertRequired(client::collateralScoreBatchSubmit, "vehicles");
    }

    @Test
    public void collateralScoreBatchStatus() throws Exception {
        Map<String, String> params = Map.of("batch_id", "b1");
        assertGet("/v1/vehicle/collateral-score/batch", params, () -> client.collateralScoreBatchStatus(params));
        assertRequired(p -> client.collateralScoreBatchStatus(strings(p)), "batch_id");
    }

    @Test
    public void watchlist() throws Exception {
        Map<String, String> params = Map.of("limit", "25", "cursor", "c1");
        assertGet("/v1/watchlist", params, () -> client.watchlist(params));
        assertGet("/v1/watchlist", Map.of(), client::watchlist);
    }

    @Test
    public void watchlistRegister() throws Exception {
        Map<String, Object> params = Map.of(
                "vins", List.of("VIN"),
                "events", List.of("recall_new", "value_shift"),
                "webhook_url", "https://example.com/hook",
                "metadata", Map.of("fleet_id", "f1"),
                "value_alert", Map.of("interval_days", 7, "threshold_percent", 8));
        assertBody("POST", "/v1/watchlist/register", params, () -> client.watchlistRegister(params));
        assertRequired(client::watchlistRegister, "vins", "events", "webhook_url");
    }

    @Test
    public void watchlistUnregister() throws Exception {
        Map<String, Object> params = Map.of("vins", List.of("VIN"));
        assertBody("DELETE", "/v1/watchlist/unregister", params, () -> client.watchlistUnregister(params));
        assertRequired(client::watchlistUnregister, "vins");
    }

    @Test
    public void watchlistDashboard() throws Exception {
        assertGet("/v1/watchlist/dashboard", Map.of(), client::watchlistDashboard);
    }

    @Test
    public void watchlistTest() throws Exception {
        Map<String, String> params = Map.of("vin", "VIN");
        assertBody("POST", "/v1/watchlist/test", params, () -> client.watchlistTest(params));
        assertRequired(client::watchlistTest, "vin");
    }

    @Test
    public void watchlistEvents() throws Exception {
        Map<String, String> params = Map.of("limit", "25", "cursor", "c1");
        assertGet("/v1/watchlist/events", params, () -> client.watchlistEvents(params));
        assertGet("/v1/watchlist/events", Map.of(), client::watchlistEvents);
    }

    @Test
    public void nullValuesAreLeftOutAndTheCallersMapDoesNotChange() throws Exception {
        Map<String, Object> loan = new HashMap<>(LOAN);
        loan.put("loan_term_months", null);
        Map<String, Object> before = new HashMap<>(loan);
        Map<String, Object> expected = new HashMap<>(LOAN);
        expected.remove("loan_term_months");
        assertBody("POST", "/v1/vehicle/collateral-score", expected, () -> client.collateralScore(loan));
        assertEquals(before, loan);

        Map<String, String> page = new HashMap<>();
        page.put("cursor", null);
        assertGet("/v1/watchlist", Map.of(), () -> client.watchlist(page));
    }

    @Test
    public void theApiKeyIsEncodedInEveryKindOfUrl() throws Exception {
        String imageUrl = "https://example.com/a.jpg";
        Map<String, Object> image = Map.of("image", imageUrl);
        for (Call call : List.<Call>of(
                () -> client.specs(Map.of("vin", "VIN")),
                () -> client.plateImageRecognition(imageUrl),
                () -> client.vinOcr(imageUrl),
                () -> client.recallsBatchSubmit(List.of("VIN")),
                () -> client.watchlistUnregister(Map.of("vins", List.of("VIN"))))) {
            call.run();
            assertEquals("key=" + ENCODED_KEY + "&source=java", rawQuery.replace("&vin=VIN", ""));
        }
        assertBody("POST", "/platerecognition", image, () -> client.plateImageRecognition(imageUrl));
        assertBody("POST", "/v1/vinocr", image, () -> client.vinOcr(imageUrl));
    }
}
