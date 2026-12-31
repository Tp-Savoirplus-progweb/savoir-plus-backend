package cm.savoirplus.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** La vraie passerelle, devant un faux service qui note ce qu'il reçoit. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayRoutesTest {

    private static final String SITE = "http://localhost:3000";
    private static final List<String> received = new CopyOnWriteArrayList<>();
    private static final HttpServer fake = startFakeService();

    private final HttpClient client = HttpClient.newHttpClient();

    @Value("${local.server.port}")
    private int port;

    private static HttpServer startFakeService() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0); // port libre
            server.createContext("/", exchange -> {
                String origin = exchange.getRequestHeaders().getFirst("Origin");
                received.add(exchange.getRequestMethod() + " " + exchange.getRequestURI() + " origin=" + origin);
                // Comme un vrai service avec CORS : il répondrait à l'origine s'il la recevait.
                if (origin != null) exchange.getResponseHeaders().add("Access-Control-Allow-Origin", origin);
                exchange.sendResponseHeaders(200, -1);
                exchange.close();
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @DynamicPropertySource
    static void services(DynamicPropertyRegistry registry) {
        String url = "http://127.0.0.1:" + fake.getAddress().getPort();
        registry.add("AUTH_SERVICE_URL", () -> url);
        registry.add("CATALOG_SERVICE_URL", () -> url);
        registry.add("CORS_ALLOWED_ORIGINS", () -> SITE);
    }

    @AfterAll
    static void stop() {
        fake.stop(0);
    }

    @BeforeEach
    void clear() {
        received.clear();
    }

    private HttpResponse<String> send(String method, String path, String... headers) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .method(method, HttpRequest.BodyPublishers.noBody());
        if (headers.length > 0) request.headers(headers);
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void authLosesTheApiPrefix() throws Exception {
        assertEquals(200, send("POST", "/api/auth/login").statusCode());
        assertEquals(List.of("POST /auth/login origin=null"), received);
    }

    @Test
    void catalogueKeepsItsPath() throws Exception {
        send("GET", "/api/catalogue/lecons");
        assertEquals(List.of("GET /api/catalogue/lecons origin=null"), received);
    }

    @Test
    void searchLosesTheApiPrefix() throws Exception {
        send("GET", "/api/catalog/search?q=ohm");
        assertEquals(List.of("GET /catalog/search?q=ohm origin=null"), received);
    }

    @Test
    void catalogLessonsKeepTheirPathButTheirSearchDoesNot() throws Exception {
        send("GET", "/api/catalog/lessons");
        send("GET", "/api/catalog/lessons/search?q=ohm");
        assertEquals(List.of(
                "GET /api/catalog/lessons origin=null",
                "GET /catalog/lessons/search?q=ohm origin=null"), received);
    }

    @Test
    void siteIsAllowedOnlyOnce() throws Exception {
        HttpResponse<String> response = send("GET", "/api/catalogue/lecons", "Origin", SITE);

        assertEquals(200, response.statusCode());
        assertEquals(List.of(SITE), response.headers().allValues("Access-Control-Allow-Origin"));
    }

    @Test
    void preflightIsAnsweredByTheGateway() throws Exception {
        // La « question préalable » du navigateur avant une connexion.
        HttpResponse<String> response = send("OPTIONS", "/api/auth/login", "Origin", SITE,
                "Access-Control-Request-Method", "POST", "Access-Control-Request-Headers", "content-type");

        assertEquals(200, response.statusCode());
        assertEquals(List.of(SITE), response.headers().allValues("Access-Control-Allow-Origin"));
        assertTrue(received.isEmpty());
    }

    @Test
    void unknownSiteIsRefused() throws Exception {
        HttpResponse<String> response = send("POST", "/api/auth/login", "Origin", "http://inconnu.example");

        assertEquals(403, response.statusCode());
        assertTrue(response.headers().allValues("Access-Control-Allow-Origin").isEmpty());
        assertTrue(received.isEmpty());
    }
}
