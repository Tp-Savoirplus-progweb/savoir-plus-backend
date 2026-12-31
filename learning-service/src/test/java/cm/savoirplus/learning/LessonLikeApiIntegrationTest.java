package cm.savoirplus.learning;

import static org.assertj.core.api.Assertions.assertThat;

import cm.savoirplus.learning.JwtTestTokens;

import cm.savoirplus.learning.repository.LessonLikeRepository;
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
class LessonLikeApiIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private LessonLikeRepository lessonLikeRepository;

    private RestClient client;

    @BeforeEach
    void setUp() {
        lessonLikeRepository.deleteAll();
        client = RestClient.builder().baseUrl("http://localhost:" + port).build();
    }

    private ResponseEntity<String> request(String method, String url, String userId) {
        RestClient.RequestHeadersSpec<?> spec = switch (method) {
            case "PUT" -> client.put().uri(url).body("");
            case "DELETE" -> client.delete().uri(url);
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
    void fullLikeUnlikeJourney() {
        ResponseEntity<String> anonymousLike = request("PUT", "/api/learning/lessons/1/likes", null);
        assertThat(anonymousLike.getStatusCode().value()).isEqualTo(401);
        assertThat(anonymousLike.getBody()).contains("\"status\":401", "\"error\"", "\"message\"", "\"timestamp\"");

        ResponseEntity<String> first = request("PUT", "/api/learning/lessons/1/likes", "10");
        assertThat(first.getStatusCode().value()).isEqualTo(200);
        assertThat(first.getBody()).contains("\"lessonId\":1", "\"liked\":true", "\"likeCount\":1");

        ResponseEntity<String> duplicate = request("PUT", "/api/learning/lessons/1/likes", "10");
        assertThat(duplicate.getStatusCode().value()).isEqualTo(200);
        assertThat(duplicate.getBody()).contains("\"liked\":true", "\"likeCount\":1");

        request("PUT", "/api/learning/lessons/1/likes", "11");
        request("PUT", "/api/learning/lessons/1/likes", "12");

        ResponseEntity<String> publicStatus = request("GET", "/api/learning/lessons/1/likes", null);
        assertThat(publicStatus.getStatusCode().value()).isEqualTo(200);
        assertThat(publicStatus.getBody()).contains("\"liked\":false", "\"likeCount\":3");

        ResponseEntity<String> userStatus = request("GET", "/api/learning/lessons/1/likes", "10");
        assertThat(userStatus.getBody()).contains("\"liked\":true", "\"likeCount\":3");

        ResponseEntity<String> unlike = request("DELETE", "/api/learning/lessons/1/likes", "10");
        assertThat(unlike.getStatusCode().value()).isEqualTo(200);
        assertThat(unlike.getBody()).contains("\"liked\":false", "\"likeCount\":2");

        ResponseEntity<String> repeatUnlike = request("DELETE", "/api/learning/lessons/1/likes", "10");
        assertThat(repeatUnlike.getStatusCode().value()).isEqualTo(200);
        assertThat(repeatUnlike.getBody()).contains("\"liked\":false", "\"likeCount\":2");

        assertThat(lessonLikeRepository.countByLessonId(1)).isEqualTo(2L);
        assertThat(lessonLikeRepository.countByLessonId(2)).isZero();
    }

    @Test
    void rejectsInvalidIdentifiers() {
        ResponseEntity<String> badLesson = request("PUT", "/api/learning/lessons/0/likes", "10");
        assertThat(badLesson.getStatusCode().value()).isEqualTo(400);

        ResponseEntity<String> textLesson = request("GET", "/api/learning/lessons/abc/likes", "10");
        assertThat(textLesson.getStatusCode().value()).isEqualTo(400);
    }
}
