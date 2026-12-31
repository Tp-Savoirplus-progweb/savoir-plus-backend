package cm.savoirplus.learning;

import static org.assertj.core.api.Assertions.assertThat;

import cm.savoirplus.learning.JwtTestTokens;

import cm.savoirplus.learning.entity.LessonProgressId;
import cm.savoirplus.learning.repository.LessonProgressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class LessonProgressApiIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    private RestClient client;

    @BeforeEach
    void setUp() {
        lessonProgressRepository.deleteAll();
        client = RestClient.builder().baseUrl("http://localhost:" + port).build();
    }

    private ResponseEntity<String> request(String method, String url, String userId, String jsonBody) {
        RestClient.RequestHeadersSpec<?> spec = switch (method) {
            case "PUT" -> client.put().uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(jsonBody == null ? "" : jsonBody);
            default -> client.get().uri(url);
        };
        if (userId != null) {
            String token = "abc".equals(userId) ? "jeton-invalide" : JwtTestTokens.pour(Integer.parseInt(userId));
            spec = spec.header("Authorization", "Bearer " + token);
        }
        return spec.retrieve()
                .onStatus(status -> true, (req, res) -> { })
                .toEntity(String.class);
    }

    @Test
    void saveAndResumeLastPosition() {
        String url = "/api/learning/lessons/1/progress";

        assertThat(request("GET", url, null, null).getStatusCode().value()).isEqualTo(401);
        assertThat(request("PUT", url, null, "{\"chapterId\":3,\"lastPositionSeconds\":42}")
                .getStatusCode().value()).isEqualTo(401);

        ResponseEntity<String> initial = request("GET", url, "10", null);
        assertThat(initial.getStatusCode().value()).isEqualTo(200);
        assertThat(initial.getBody()).contains("\"lessonId\":1", "\"chapterId\":null",
                "\"lastPositionSeconds\":0", "\"completed\":false", "\"lastViewedAt\":null");

        ResponseEntity<String> saved = request("PUT", url, "10", "{\"chapterId\":3,\"lastPositionSeconds\":42}");
        assertThat(saved.getStatusCode().value()).isEqualTo(200);
        assertThat(saved.getBody()).contains("\"lessonId\":1", "\"chapterId\":3",
                "\"lastPositionSeconds\":42", "\"completed\":false", "\"lastViewedAt\"");

        ResponseEntity<String> resumed = request("GET", url, "10", null);
        assertThat(resumed.getBody()).contains("\"chapterId\":3", "\"lastPositionSeconds\":42");

        var firstRow = lessonProgressRepository.findById(new LessonProgressId(10, 1)).orElseThrow();
        assertThat(firstRow.getWatchedSeconds()).isZero();
        assertThat(firstRow.isCompleted()).isFalse();

        ResponseEntity<String> updated = request("PUT", url, "10", "{\"chapterId\":3,\"lastPositionSeconds\":180}");
        assertThat(updated.getStatusCode().value()).isEqualTo(200);
        assertThat(updated.getBody()).contains("\"lastPositionSeconds\":180");

        var updatedRow = lessonProgressRepository.findById(new LessonProgressId(10, 1)).orElseThrow();
        assertThat(updatedRow.getFirstViewedAt()).isEqualTo(firstRow.getFirstViewedAt());
        assertThat(updatedRow.getLastViewedAt()).isAfterOrEqualTo(firstRow.getLastViewedAt());

        assertThat(request("GET", url, "11", null).getBody()).contains("\"lastPositionSeconds\":0");
        assertThat(lessonProgressRepository.count()).isEqualTo(1L);
    }

    @Test
    void rejectsInvalidInputs() {
        String url = "/api/learning/lessons/1/progress";

        assertThat(request("PUT", url, "10", "{\"lastPositionSeconds\":10}").getStatusCode().value())
                .isEqualTo(400);
        assertThat(request("PUT", url, "10", "{\"chapterId\":0,\"lastPositionSeconds\":10}")
                .getStatusCode().value()).isEqualTo(400);
        assertThat(request("PUT", url, "10", "{\"chapterId\":3,\"lastPositionSeconds\":-1}")
                .getStatusCode().value()).isEqualTo(400);
        assertThat(request("PUT", url, "10", "{").getStatusCode().value()).isEqualTo(400);
        assertThat(request("PUT", url, "0", "{\"chapterId\":3,\"lastPositionSeconds\":10}")
                .getStatusCode().value()).isEqualTo(401);
        assertThat(request("PUT", url, "abc", "{\"chapterId\":3,\"lastPositionSeconds\":10}")
                .getStatusCode().value()).isEqualTo(401);
        assertThat(request("GET", "/api/learning/lessons/0/progress", "10", null).getStatusCode().value())
                .isEqualTo(400);
    }
}
