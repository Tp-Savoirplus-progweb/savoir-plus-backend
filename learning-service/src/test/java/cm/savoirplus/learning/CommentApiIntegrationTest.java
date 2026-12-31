package cm.savoirplus.learning;

import static org.assertj.core.api.Assertions.assertThat;

import cm.savoirplus.learning.JwtTestTokens;

import cm.savoirplus.learning.entity.Comment;
import cm.savoirplus.learning.repository.CommentRepository;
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
class CommentApiIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private CommentRepository commentRepository;

    private RestClient client;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        client = RestClient.builder().baseUrl("http://localhost:" + port).build();
    }

    private ResponseEntity<String> request(String method, String url, String userId, String jsonBody) {
        RestClient.RequestHeadersSpec<?> spec = switch (method) {
            case "POST" -> client.post().uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(jsonBody == null ? "" : jsonBody);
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

    private ResponseEntity<String> postComment(String url, String userId, String body) {
        String json = "{\"body\":\"" + body.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}";
        return request("POST", url, userId, json);
    }

    @Test
    void fullCommentLifecycle() {
        String url = "/api/learning/lessons/1/comments";

        ResponseEntity<String> anonymous = postComment(url, null, "Bonjour");
        assertThat(anonymous.getStatusCode().value()).isEqualTo(401);
        assertThat(anonymous.getBody()).contains("\"status\":401");

        ResponseEntity<String> first = postComment(url, "10", "  Première question  ");
        assertThat(first.getStatusCode().value()).isEqualTo(201);
        assertThat(first.getBody()).contains("\"lessonId\":1", "\"userId\":10", "\"body\":\"Première question\"",
                "\"id\"", "\"createdAt\"");

        ResponseEntity<String> second = postComment(url, "11", "Merci pour cette leçon");
        assertThat(second.getStatusCode().value()).isEqualTo(201);

        Comment hidden = new Comment(12, 1, "Commentaire masqué");
        hidden.setStatus("masque");
        commentRepository.saveAndFlush(hidden);

        ResponseEntity<String> list = request("GET", url, null, null);
        assertThat(list.getStatusCode().value()).isEqualTo(200);
        assertThat(list.getBody()).contains("Première question", "Merci pour cette leçon")
                .doesNotContain("Commentaire masqué");

        Integer firstId = commentRepository.findAll().stream()
                .filter(c -> c.getBody().equals("Première question"))
                .findFirst().orElseThrow().getId();

        ResponseEntity<String> deleteOther = request("DELETE", url + "/" + firstId, "11", null);
        assertThat(deleteOther.getStatusCode().value()).isEqualTo(403);
        assertThat(deleteOther.getBody()).contains("\"status\":403");

        ResponseEntity<String> deleteAnonymous = request("DELETE", url + "/" + firstId, null, null);
        assertThat(deleteAnonymous.getStatusCode().value()).isEqualTo(401);

        ResponseEntity<String> deleteOwn = request("DELETE", url + "/" + firstId, "10", null);
        assertThat(deleteOwn.getStatusCode().value()).isEqualTo(204);
        assertThat(commentRepository.findById(firstId).orElseThrow().getStatus()).isEqualTo("supprime");

        ResponseEntity<String> repeatDelete = request("DELETE", url + "/" + firstId, "10", null);
        assertThat(repeatDelete.getStatusCode().value()).isEqualTo(404);

        ResponseEntity<String> afterDelete = request("GET", url, "10", null);
        assertThat(afterDelete.getBody()).doesNotContain("Première question")
                .contains("Merci pour cette leçon");
    }

    @Test
    void rejectsInvalidInputs() {
        String url = "/api/learning/lessons/1/comments";

        assertThat(postComment(url, "10", "   ").getStatusCode().value()).isEqualTo(400);
        assertThat(postComment(url, "10", "a".repeat(1001)).getStatusCode().value()).isEqualTo(400);
        assertThat(request("POST", url, "10", "{").getStatusCode().value()).isEqualTo(400);
        assertThat(postComment("/api/learning/lessons/0/comments", "10", "Valide").getStatusCode().value())
                .isEqualTo(400);

        ResponseEntity<String> created = postComment(url, "10", "Valide");
        Integer id = commentRepository.findAll().getFirst().getId();
        assertThat(created.getStatusCode().value()).isEqualTo(201);
        assertThat(request("DELETE", "/api/learning/lessons/2/comments/" + id, "10", null).getStatusCode().value())
                .isEqualTo(404);
        assertThat(request("DELETE", url + "/9999", "10", null).getStatusCode().value()).isEqualTo(404);
        assertThat(request("DELETE", url + "/0", "10", null).getStatusCode().value()).isEqualTo(400);
    }
}
