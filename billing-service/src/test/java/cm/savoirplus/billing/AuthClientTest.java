package cm.savoirplus.billing;

import cm.savoirplus.billing.client.AuthClient;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Un faux auth-service, qui répond sur cet ordinateur pendant le test. */
class AuthClientTest {
    HttpServer server;
    String url;
    List<String> requests = new ArrayList<>();
    int status = 200;

    @BeforeEach
    void startFakeAuthService() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0); // 0 = un port libre
        server.createContext("/auth/admin/users", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            requests.add(query + " " + exchange.getRequestHeaders().getFirst("Authorization"));
            int page = query.contains("page=0") ? 0 : 1;
            // Deux pages, avec les champs que renvoie le vrai auth-service.
            String ids = page == 0 ? "{\"id\":10,\"fullName\":\"A\"},{\"id\":11,\"fullName\":\"B\"}" : "{\"id\":12,\"fullName\":\"C\"}";
            byte[] body = ("{\"items\":[" + ids + "],\"total\":3,\"page\":" + page + ",\"totalPages\":2}")
                .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        url = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stopFakeAuthService() { server.stop(0); }

    @Test
    void readsEveryPageAndForwardsTheAdminToken() {
        Set<Integer> ids = new AuthClient(url).activeStudentIds(2, "Bearer jeton-de-test");

        assertEquals(Set.of(10, 11, 12), ids);
        assertEquals(List.of(
            "classId=2&active=true&page=0&size=50 Bearer jeton-de-test",
            "classId=2&active=true&page=1&size=50 Bearer jeton-de-test"), requests);
    }

    @Test
    void errorAnswerBecomesUnavailable() {
        status = 500;

        assertThrows(AuthServiceUnavailableException.class,
            () -> new AuthClient(url).activeStudentIds(2, "Bearer x"));
    }

    @Test
    void stoppedServiceBecomesUnavailable() {
        server.stop(0);

        assertThrows(AuthServiceUnavailableException.class,
            () -> new AuthClient(url).activeStudentIds(2, "Bearer x"));
    }
}
