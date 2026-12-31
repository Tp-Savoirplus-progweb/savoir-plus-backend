package cm.savoirplus.billing.client;

import cm.savoirplus.billing.AuthServiceUnavailableException;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/** Appelle auth-service pour connaître les élèves actifs d'une classe. */
@Component
public class AuthClient {
    private static final int PAGE_SIZE = 50;

    /** La partie de la réponse d'auth-service qui nous intéresse. */
    record Student(Integer id) {}
    record StudentPage(List<Student> items, int totalPages) {}

    private final RestClient http;

    public AuthClient(@Value("${AUTH_SERVICE_URL:http://localhost:8081}") String url) {
        // Délais maximum : on n'attend pas indéfiniment un service en panne.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.http = RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    /** Lit toutes les pages. authorization est l'en-tête « Bearer ... » de l'admin, retransmis tel quel. */
    public Set<Integer> activeStudentIds(Integer classId, String authorization) {
        Set<Integer> ids = new LinkedHashSet<>(); // un Set ne garde pas deux fois le même élève
        int page = 0;
        int totalPages;
        do {
            StudentPage result = fetch(classId, page, authorization);
            result.items().forEach(student -> ids.add(student.id()));
            totalPages = result.totalPages();
            page++;
        } while (page < totalPages);
        return ids;
    }

    private StudentPage fetch(Integer classId, int page, String authorization) {
        try {
            StudentPage result = http.get()
                .uri("/auth/admin/users?classId={classId}&active=true&page={page}&size={size}",
                     classId, page, PAGE_SIZE)
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(StudentPage.class);
            if (result == null || result.items() == null) {
                throw new AuthServiceUnavailableException("Réponse d'auth-service incomprise");
            }
            return result;
        } catch (RestClientResponseException e) {
            throw new AuthServiceUnavailableException(
                "auth-service a répondu par une erreur (code " + e.getStatusCode().value() + ")");
        } catch (RestClientException e) {
            throw new AuthServiceUnavailableException("auth-service ne répond pas, réessayez plus tard");
        }
    }
}
