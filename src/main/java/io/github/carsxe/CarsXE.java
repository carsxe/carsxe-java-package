package io.github.carsxe;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.io.JsonEOFException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CarsXE {
    // The slowest API endpoints can take 9 minutes, so the read timeout is longer than that.
    private static final int DEFAULT_CONNECT_TIMEOUT_MS = 60_000;
    private static final int DEFAULT_READ_TIMEOUT_MS = 600_000;

    private final String apiKey;
    final int connectTimeoutMs;
    final int readTimeoutMs;

    /** Waits up to 1 minute to connect and up to 10 minutes for data. */
    public CarsXE(String apiKey) {
        this.apiKey = apiKey;
        this.connectTimeoutMs = defaultTimeout("sun.net.client.defaultConnectTimeout", DEFAULT_CONNECT_TIMEOUT_MS);
        this.readTimeoutMs = defaultTimeout("sun.net.client.defaultReadTimeout", DEFAULT_READ_TIMEOUT_MS);
    }

    /**
     * Creates a client with your own timeouts.
     *
     * @param apiKey         your CarsXE API key
     * @param connectTimeout the longest wait for a connection. Zero means no limit.
     * @param readTimeout    the longest wait for data from the API. Zero means no limit.
     */
    public CarsXE(String apiKey, Duration connectTimeout, Duration readTimeout) {
        this.apiKey = apiKey;
        this.connectTimeoutMs = toMillis("connectTimeout", connectTimeout);
        this.readTimeoutMs = toMillis("readTimeout", readTimeout);
    }

    /** Java's own system properties for these timeouts keep working when they are set. Negative means no limit. */
    private static int defaultTimeout(String property, int fallback) {
        return Math.max(0, Integer.getInteger(property, fallback));
    }

    private static int toMillis(String name, Duration timeout) {
        if (timeout == null || timeout.isNegative()) {
            throw new IllegalArgumentException(name + " must be zero or more");
        }
        if (timeout.isZero()) {
            return 0;
        }
        // Less than 1 ms must not become 0, which means no limit.
        boolean tooLong = timeout.compareTo(Duration.ofMillis(Integer.MAX_VALUE)) > 0;
        return tooLong ? Integer.MAX_VALUE : (int) Math.max(1, timeout.toMillis());
    }

    // Not private, so that the tests can use a local server.
    String getBaseUrl() {
        return "https://api.carsxe.com";
    }

    private static String encode(String value) throws Exception {
        return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
    }

    private String buildUrl(String endpoint, Map<String, String> params) throws Exception {
        StringBuilder urlBuilder = new StringBuilder(
                getBaseUrl() + "/" + endpoint + "?key=" + encode(String.valueOf(apiKey)) + "&source=java");
        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (entry.getValue() != null) {
                    urlBuilder.append("&")
                            .append(encode(entry.getKey()))
                            .append("=")
                            .append(encode(entry.getValue()));
                }
            }
        }
        return urlBuilder.toString();
    }

    private String readResponse(HttpURLConnection conn) throws Exception {
        int responseCode = conn.getResponseCode();
        InputStream stream = (responseCode >= 200 && responseCode < 300)
                ? conn.getInputStream()
                : conn.getErrorStream();
        if (stream == null) {
            return "";
        }
        return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    }

    private Map<String, Object> parseJson(String json) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(json,
                    new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {
                    });
        } catch (JsonProcessingException error) {
            throw safeJsonError(error);
        }
    }

    /**
     * Java and Jackson can put a redirect URL or part of the response in an error, and both can
     * hold the API key. So the SDK throws a new error of the same type with its own message. The
     * original error is not the cause, because logging would print its message too.
     */
    private static Exception safeError(Exception error) {
        StringBuilder types = new StringBuilder(error.getClass().getSimpleName());
        Throwable cause = error.getCause();
        for (int i = 0; cause != null && i < 5; i++, cause = cause.getCause()) {
            types.append(", caused by ").append(cause.getClass().getSimpleName());
        }
        String message = "CarsXE request failed: " + types;

        Exception safe = null;
        for (Class<?> type = error.getClass(); safe == null && type != Exception.class; type = type.getSuperclass()) {
            try {
                safe = (Exception) type.getConstructor(String.class).newInstance(message);
            } catch (ReflectiveOperationException e) {
                // This type has no public constructor with only a message. Try its parent.
            }
        }
        if (safe == null) {
            safe = new IOException(message);
        }
        safe.setStackTrace(error.getStackTrace());
        return safe;
    }

    private static JsonProcessingException safeJsonError(JsonProcessingException error) {
        String message = "CarsXE returned a response that cannot be read as a JSON object";
        JsonProcessingException safe;
        if (error instanceof JsonEOFException) {
            safe = new JsonEOFException(null, null, message);
        } else if (error instanceof JsonParseException) {
            safe = new JsonParseException((JsonParser) null, message);
        } else {
            safe = MismatchedInputException.from(null, Map.class, message);
        }
        safe.setStackTrace(error.getStackTrace());
        return safe;
    }

    /** Sends the request and returns the response body. Every request goes through here. */
    private String request(String method, String urlString, String jsonBody) throws Exception {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(urlString).openConnection();
            conn.setConnectTimeout(connectTimeoutMs);
            conn.setReadTimeout(readTimeoutMs);
            conn.setRequestMethod(method);
            if (jsonBody != null) {
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                conn.getOutputStream().write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }
            return readResponse(conn);
        } catch (Exception error) {
            throw safeError(error);
        }
    }

    private Map<String, Object> fetch(String urlString) throws Exception {
        return parseJson(request("GET", urlString, null));
    }

    private String fetchRaw(String urlString) throws Exception {
        return request("GET", urlString, null);
    }

    private Map<String, Object> post(String urlString, String jsonBody) throws Exception {
        return parseJson(request("POST", urlString, jsonBody));
    }

    private Map<String, Object> delete(String urlString, String jsonBody) throws Exception {
        return parseJson(request("DELETE", urlString, jsonBody));
    }

    private static void require(Map<String, ?> params, String... names) {
        for (String name : names) {
            if (params == null || params.get(name) == null) {
                throw new IllegalArgumentException("Missing required parameter: " + name);
            }
        }
    }

    /** Like query parameters, null values are left out. */
    private static String toJson(Map<String, ?> params) throws Exception {
        Map<String, Object> body = new HashMap<>(params);
        body.values().removeIf(value -> value == null);
        return new ObjectMapper().writeValueAsString(body);
    }

    public Map<String, Object> specs(Map<String, String> params) throws Exception {
        String url = buildUrl("specs", params);
        return fetch(url);
    }

    // marketvalue: GET /v2/marketvalue
    // Required: vin
    // Optional: state (US state code), mileage (numeric), condition (excellent|clean|average|rough)
    public Map<String, Object> marketvalue(Map<String, String> params) throws Exception {
        String url = buildUrl("v2/marketvalue", params);
        return fetch(url);
    }

    // marketvalueV1: GET /marketvalue. Legacy v1 endpoint, use marketvalue (v2) for new code.
    // Required: vin
    // Optional: format (keep the default, json, because this method parses JSON)
    public Map<String, Object> marketvalueV1(Map<String, String> params) throws Exception {
        require(params, "vin");
        String url = buildUrl("marketvalue", params);
        return fetch(url);
    }

    public Map<String, Object> history(Map<String, String> params) throws Exception {
        String url = buildUrl("history", params);
        return fetch(url);
    }

    public Map<String, Object> recalls(Map<String, String> params) throws Exception {
        String url = buildUrl("v1/recalls", params);
        return fetch(url);
    }

    public Map<String, Object> internationalVinDecoder(Map<String, String> params) throws Exception {
        String url = buildUrl("v1/international-vin-decoder", params);
        return fetch(url);
    }

    public Map<String, Object> platedecoder(Map<String, String> params) throws Exception {
        String url = buildUrl("v2/platedecoder", params);
        return fetch(url);
    }

    public Map<String, Object> plateImageRecognition(String imageUrl) throws Exception {
        String url = buildUrl("platerecognition", null);
        String jsonBody = "{\"image\":\"" + imageUrl + "\"}";

        return post(url, jsonBody);
    }

    public Map<String, Object> vinOcr(String imageUrl) throws Exception {
        String url = buildUrl("v1/vinocr", null);
        String jsonBody = "{\"image\":\"" + imageUrl + "\"}";

        return post(url, jsonBody);
    }

    public Map<String, Object> yearMakeModel(Map<String, String> params) throws Exception {
        String url = buildUrl("v1/ymm", params);
        return fetch(url);
    }

    public Map<String, Object> images(Map<String, String> params) throws Exception {
        String url = buildUrl("images", params);
        return fetch(url);
    }

    public Map<String, Object> obdcodesdecoder(Map<String, String> params) throws Exception {
        String url = buildUrl("obdcodesdecoder", params);
        return fetch(url);
    }

    public Map<String, Object> LienAndTheft(Map<String, String> params) throws Exception {
        String url = buildUrl("v1/lien-theft", params);
        return fetch(url);
    }

    // recallsYmm: GET /v1/recalls-ymm
    // Required: year, make, model
    public Map<String, Object> recallsYmm(Map<String, String> params) throws Exception {
        String url = buildUrl("v1/recalls-ymm", params);
        return fetch(url);
    }

    // recallsBatchSubmit: POST /v1/recalls-batch/submit
    // Provide at least one of: vins (List<String>), csv, csvUrl
    // Optional: webhookUrl
    public Map<String, Object> recallsBatchSubmit(Map<String, Object> body) throws Exception {
        String url = buildUrl("v1/recalls-batch/submit", new HashMap<String, String>());
        ObjectMapper mapper = new ObjectMapper();
        String jsonBody = mapper.writeValueAsString(body == null ? new HashMap<String, Object>() : body);

        return post(url, jsonBody);
    }

    public Map<String, Object> recallsBatchSubmit(List<String> vins) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("vins", vins);
        return recallsBatchSubmit(body);
    }

    // recallsBatchStatus: GET /v1/recalls-batch/status
    // Required: batchId
    public Map<String, Object> recallsBatchStatus(Map<String, String> params) throws Exception {
        String url = buildUrl("v1/recalls-batch/status", params);
        return fetch(url);
    }

    // recallsBatchResults: GET /v1/recalls-batch/results
    // Required: batchId
    public Map<String, Object> recallsBatchResults(Map<String, String> params) throws Exception {
        String url = buildUrl("v1/recalls-batch/results", params);
        return fetch(url);
    }

    // recallsBatchDownload: GET /v1/recalls-batch/download
    // Required: batchId
    // Returns CSV text
    public String recallsBatchDownload(Map<String, String> params) throws Exception {
        String url = buildUrl("v1/recalls-batch/download", params);
        return fetchRaw(url);
    }

    // ymmOptions: GET /v1/ymm-options
    // Optional: year, make, model, dimension (years|makes|models|trims|variants), trim
    public Map<String, Object> ymmOptions(Map<String, String> params) throws Exception {
        String url = buildUrl("v1/ymm-options", params);
        return fetch(url);
    }

    // recallsCampaigns: GET /v1/recalls-campaigns
    // Required: make, code
    public Map<String, Object> recallsCampaigns(Map<String, String> params) throws Exception {
        require(params, "make", "code");
        String url = buildUrl("v1/recalls-campaigns", params);
        return fetch(url);
    }

    // recallsCampaignsBulk: POST /v1/recalls-campaigns/bulk
    // Required: make, codes (List<String>, 1 to 100 codes for one make)
    public Map<String, Object> recallsCampaignsBulk(Map<String, ?> body) throws Exception {
        require(body, "make", "codes");
        String url = buildUrl("v1/recalls-campaigns/bulk", null);
        return post(url, toJson(body));
    }

    // vehicleDimensions: GET /v1/vehicle/dimensions
    // Exactly one of: vin; plate and state (US); or year, make, model and trim
    public Map<String, Object> vehicleDimensions(Map<String, String> params) throws Exception {
        String url = buildUrl("v1/vehicle/dimensions", params);
        return fetch(url);
    }

    // vehicleClassify: POST /v1/vehicle/classify
    // Required: imageUrl (public URL of an image that shows one US plate)
    public Map<String, Object> vehicleClassify(String imageUrl) throws Exception {
        if (imageUrl == null) {
            throw new IllegalArgumentException("Missing required parameter: imageUrl");
        }
        String url = buildUrl("v1/vehicle/classify", null);
        return post(url, toJson(Map.of("upload_url", imageUrl)));
    }

    // vehicleTco: GET /v1/vehicle/tco
    // Required: vin, zip, annual_miles
    // Optional: years
    public Map<String, Object> vehicleTco(Map<String, String> params) throws Exception {
        require(params, "vin", "zip", "annual_miles");
        String url = buildUrl("v1/vehicle/tco", params);
        return fetch(url);
    }

    // collateralScore: POST /v1/vehicle/collateral-score
    // Required: vin, mileage (Integer), zip (String)
    // Optional: loan_term_months (Integer)
    public Map<String, Object> collateralScore(Map<String, ?> body) throws Exception {
        require(body, "vin", "mileage", "zip");
        String url = buildUrl("v1/vehicle/collateral-score", null);
        return post(url, toJson(body));
    }

    // collateralScoreBatchSubmit: POST /v1/vehicle/collateral-score/batch
    // Required: vehicles (List of 1 to 500 maps with the collateralScore parameters)
    // Optional: webhook_url
    public Map<String, Object> collateralScoreBatchSubmit(Map<String, ?> body) throws Exception {
        require(body, "vehicles");
        String url = buildUrl("v1/vehicle/collateral-score/batch", null);
        return post(url, toJson(body));
    }

    // collateralScoreBatchStatus: GET /v1/vehicle/collateral-score/batch
    // Required: batch_id
    public Map<String, Object> collateralScoreBatchStatus(Map<String, String> params) throws Exception {
        require(params, "batch_id");
        String url = buildUrl("v1/vehicle/collateral-score/batch", params);
        return fetch(url);
    }

    // watchlist: GET /v1/watchlist
    // Optional: limit, cursor
    public Map<String, Object> watchlist(Map<String, String> params) throws Exception {
        String url = buildUrl("v1/watchlist", params);
        return fetch(url);
    }

    public Map<String, Object> watchlist() throws Exception {
        return watchlist(null);
    }

    // watchlistRegister: POST /v1/watchlist/register
    // Required: vins (List<String>, 1 to 25 VINs), webhook_url,
    //           events (List<String> of recall_new, recall_remedy_available, value_shift)
    // Optional: metadata (Map), value_alert (Map with interval_days, threshold_percent,
    //           comparison_days; only with value_shift)
    public Map<String, Object> watchlistRegister(Map<String, ?> body) throws Exception {
        require(body, "vins", "events", "webhook_url");
        String url = buildUrl("v1/watchlist/register", null);
        return post(url, toJson(body));
    }

    // watchlistUnregister: DELETE /v1/watchlist/unregister
    // Required: vins (List<String>, 1 to 25 VINs)
    public Map<String, Object> watchlistUnregister(Map<String, ?> body) throws Exception {
        require(body, "vins");
        String url = buildUrl("v1/watchlist/unregister", null);
        return delete(url, toJson(body));
    }

    // watchlistDashboard: GET /v1/watchlist/dashboard
    public Map<String, Object> watchlistDashboard() throws Exception {
        String url = buildUrl("v1/watchlist/dashboard", null);
        return fetch(url);
    }

    // watchlistTest: POST /v1/watchlist/test
    // Required: vin
    public Map<String, Object> watchlistTest(Map<String, ?> body) throws Exception {
        require(body, "vin");
        String url = buildUrl("v1/watchlist/test", null);
        return post(url, toJson(body));
    }

    // watchlistEvents: GET /v1/watchlist/events
    // Optional: limit, cursor
    public Map<String, Object> watchlistEvents(Map<String, String> params) throws Exception {
        String url = buildUrl("v1/watchlist/events", params);
        return fetch(url);
    }

    public Map<String, Object> watchlistEvents() throws Exception {
        return watchlistEvents(null);
    }
}
