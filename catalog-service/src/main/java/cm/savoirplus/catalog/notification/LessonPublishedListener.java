package cm.savoirplus.catalog.notification;

import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Prévient billing-service pour qu'il crée les notifications des élèves.
 * Un échec ne doit jamais gêner la publication : on écrit seulement un avertissement.
 */
@Component
public class LessonPublishedListener {

    private static final Logger log = LoggerFactory.getLogger(LessonPublishedListener.class);

    private final RestClient http;

    public LessonPublishedListener(@Value("${savoirplus.billing.url:http://localhost:8084}") String billingUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.http = RestClient.builder().baseUrl(billingUrl).requestFactory(factory).build();
    }

    // AFTER_COMMIT : seulement quand la leçon est vraiment enregistrée dans la base.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onLessonPublished(LessonPublished event) {
        String authorization = currentAuthorization();
        if (authorization == null) {
            log.warn("Leçon {} publiée sans jeton : aucune notification envoyée", event.lessonId());
            return;
        }
        try {
            http.post()
                    .uri("/api/billing/admin/notifications/new-lesson")
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(event) // {"lessonId": ..., "classId": ...}
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            log.warn("Leçon {} : billing-service a refusé l'appel (code {}), aucune notification",
                    event.lessonId(), e.getStatusCode().value());
        } catch (RuntimeException e) {
            // On écrit le type de l'erreur, pas son message : il pourrait contenir le jeton.
            log.warn("Leçon {} : billing-service injoignable ({}), aucune notification",
                    event.lessonId(), e.getClass().getSimpleName());
        }
    }

    /** L'en-tête Authorization de la requête en cours, ou null. */
    private String currentAuthorization() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
        }
        return null;
    }
}
