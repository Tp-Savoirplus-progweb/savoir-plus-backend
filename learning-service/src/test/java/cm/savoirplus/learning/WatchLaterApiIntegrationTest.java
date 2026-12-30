package cm.savoirplus.learning;

import static org.assertj.core.api.Assertions.assertThat;

import cm.savoirplus.learning.repository.WatchLaterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class WatchLaterApiIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private WatchLaterRepository watchLaterRepository;

    private RestClient client;

    @BeforeEach
    void setUp() {
        watchLaterRepository.deleteAll();
        client = RestClient.builder().baseUrl("http://localhost:" + port).build();
    }

    private ResponseEntity<String> request(String method, String url, String userId) {
        RestClient.RequestHeadersSpec<?> spec = switch (method) {
            case "PUT" -> client.put().uri(url).body("");
            case "DELETE" -> client.delete().uri(url);
            default -> client.get().uri(url);
        };
        if (userId != null) {
            spec = spec.header("X-User-Id", userId);
        }
        return spec.retrieve()
                .onStatus(status -> true, (req, res) -> { })
                .toEntity(String.class);
    }

    @Test
    void fullWatchLaterJourney() {
        assertThat(request("GET", "/learning/watch-later", null).getStatusCode().value()).isEqualTo(401);
        assertThat(request("PUT", "/learning/lessons/1/watch-later", null).getStatusCode().value()).isEqualTo(401);
        assertThat(request("DELETE", "/learning/lessons/1/watch-later", null).getStatusCode().value()).isEqualTo(401);

        ResponseEntity<String> first = request("PUT", "/learning/lessons/1/watch-later", "10");
        assertThat(first.getStatusCode().value()).isEqualTo(200);
        assertThat(first.getBody()).contains("\"lessonId\":1", "\"addedAt\"");

        ResponseEntity<String> duplicate = request("PUT", "/learning/lessons/1/watch-later", "10");
        assertThat(duplicate.getStatusCode().value()).isEqualTo(200);
        assertThat(duplicate.getBody()).isEqualTo(first.getBody());

        request("PUT", "/learning/lessons/2/watch-later", "10");
        request("PUT", "/learning/lessons/3/watch-later", "11");

        ResponseEntity<String> list = request("GET", "/learning/watch-later", "10");
        assertThat(list.getStatusCode().value()).isEqualTo(200);
        assertThat(list.getBody()).contains("\"lessonId\":1", "\"lessonId\":2", "\"addedAt\"")
                .doesNotContain("\"lessonId\":3");

        ResponseEntity<String> remove = request("DELETE", "/learning/lessons/1/watch-later", "10");
        assertThat(remove.getStatusCode().value()).isEqualTo(204);

        ResponseEntity<String> repeatRemove = request("DELETE", "/learning/lessons/1/watch-later", "10");
        assertThat(repeatRemove.getStatusCode().value()).isEqualTo(204);

        ResponseEntity<String> afterRemove = request("GET", "/learning/watch-later", "10");
        assertThat(afterRemove.getBody()).doesNotContain("\"lessonId\":1").contains("\"lessonId\":2");

        assertThat(watchLaterRepository.count()).isEqualTo(2L);
    }

    @Test
    void rejectsInvalidIdentifiers() {
        assertThat(request("GET", "/learning/watch-later", "-1").getStatusCode().value()).isEqualTo(400);
        assertThat(request("GET", "/learning/watch-later", "abc").getStatusCode().value()).isEqualTo(400);
        assertThat(request("PUT", "/learning/lessons/0/watch-later", "10").getStatusCode().value()).isEqualTo(400);
        assertThat(request("PUT", "/learning/lessons/abc/watch-later", "10").getStatusCode().value()).isEqualTo(400);
        assertThat(request("PUT", "/learning/lessons/1/watch-later", "0").getStatusCode().value()).isEqualTo(400);
        assertThat(request("DELETE", "/learning/lessons/0/watch-later", "10").getStatusCode().value()).isEqualTo(400);
    }
}
