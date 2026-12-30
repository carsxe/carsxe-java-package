package io.github.carsxe;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.Map;

public class TimeoutTest {
    private static final Duration SHORT = Duration.ofMillis(100);
    private static final Map<String, String> PARAMS = Map.of("vin", "VIN");

    private LocalApi api;

    @Before
    public void start() throws Exception {
        api = new LocalApi(exchange -> {
            try {
                Thread.sleep(700);
            } catch (InterruptedException e) {
                return; // The test is over.
            }
            LocalApi.respond(exchange, 200, "{\"success\":true}");
        });
    }

    @After
    public void stop() {
        api.close();
    }

    private void assertTimeout(CarsXE client) {
        SocketTimeoutException error = assertThrows(SocketTimeoutException.class, () -> client.specs(PARAMS));
        assertFalse(error.toString(), error.toString().contains("fakekey"));
    }

    private void assertNoTimeout(CarsXE client) throws Exception {
        assertEquals(Map.of("success", true), client.specs(PARAMS));
    }

    @Test
    public void theReadTimeoutCanBeChanged() throws Exception {
        assertTimeout(LocalApi.client("fakekey", api.url, SHORT, SHORT));
        assertTimeout(LocalApi.client("fakekey", api.url, SHORT, Duration.ofNanos(1)));
        assertNoTimeout(LocalApi.client("fakekey", api.url, SHORT, Duration.ofSeconds(30)));
        assertNoTimeout(LocalApi.client("fakekey", api.url, SHORT, Duration.ofDays(365)));
    }

    @Test
    public void zeroMeansNoLimit() throws Exception {
        assertNoTimeout(LocalApi.client("fakekey", api.url, Duration.ZERO, Duration.ZERO));
    }

    @Test
    public void theDefaultAllowsSlowCalls() throws Exception {
        assertNoTimeout(LocalApi.client("fakekey", api.url));
        assertEquals(60_000, new CarsXE("fakekey").connectTimeoutMs);
        assertEquals(600_000, new CarsXE("fakekey").readTimeoutMs);
    }

    @Test
    public void javasOwnTimeoutPropertyStillWorks() {
        String property = "sun.net.client.defaultReadTimeout";
        System.setProperty(property, "100");
        try {
            assertTimeout(LocalApi.client("fakekey", api.url));
        } finally {
            System.clearProperty(property);
        }
    }

    @Test
    public void negativeTimeoutPropertiesMeanNoLimit() throws Exception {
        String connect = "sun.net.client.defaultConnectTimeout";
        String read = "sun.net.client.defaultReadTimeout";
        for (String value : new String[] {"-1", "-5"}) {
            System.setProperty(connect, value);
            System.setProperty(read, value);
            try {
                CarsXE client = LocalApi.client("fakekey", api.url);
                assertEquals(0, client.connectTimeoutMs);
                assertEquals(0, client.readTimeoutMs);
                assertNoTimeout(client);
            } finally {
                System.clearProperty(connect);
                System.clearProperty(read);
            }
        }
    }

    @Test
    public void invalidTimeouts() {
        assertThrows(IllegalArgumentException.class, () -> new CarsXE("fakekey", null, SHORT));
        assertThrows(IllegalArgumentException.class, () -> new CarsXE("fakekey", SHORT, Duration.ofMillis(-1)));
    }
}
