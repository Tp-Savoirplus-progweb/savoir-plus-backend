package cm.savoirplus.catalog.notification;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Un faux billing-service, et de fausses transactions (sans base de données). */
@ExtendWith(OutputCaptureExtension.class)
class LessonPublishedListenerTest {

    private static final String TOKEN = "Bearer jeton-de-test-secret";

    @EnableTransactionManagement
    static class TestConfig {
    }

    static class FakeTransactionManager extends AbstractPlatformTransactionManager {
        @Override protected Object doGetTransaction() { return new Object(); }
        @Override protected void doBegin(Object transaction, TransactionDefinition definition) { }
        @Override protected void doCommit(DefaultTransactionStatus status) { }
        @Override protected void doRollback(DefaultTransactionStatus status) { }
    }

    private final List<String> calls = new ArrayList<>();
    private int status = 200;
    private HttpServer billing;
    private AnnotationConfigApplicationContext context;
    private TransactionTemplate transaction;

    @BeforeEach
    void setUp() throws IOException {
        billing = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0); // 0 = un port libre
        billing.createContext("/", exchange -> {
            calls.add(exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath() + " "
                    + exchange.getRequestHeaders().getFirst("Authorization") + " "
                    + new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            exchange.sendResponseHeaders(status, -1);
            exchange.close();
        });
        billing.start();

        context = new AnnotationConfigApplicationContext();
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test",
                java.util.Map.of("savoirplus.billing.url", "http://127.0.0.1:" + billing.getAddress().getPort())));
        context.register(TestConfig.class, FakeTransactionManager.class, LessonPublishedListener.class);
        context.refresh();
        transaction = new TransactionTemplate(context.getBean(PlatformTransactionManager.class));
        requestWithToken(TOKEN);
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
        context.close();
        billing.stop(0);
    }

    private void requestWithToken(String authorization) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (authorization != null) request.addHeader("Authorization", authorization);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    private void publishAndCommit() {
        transaction.executeWithoutResult(s -> context.publishEvent(new LessonPublished(7, 2)));
    }

    @Test
    void callsBillingOnlyAfterCommit() {
        transaction.executeWithoutResult(s -> {
            context.publishEvent(new LessonPublished(7, 2));
            assertTrue(calls.isEmpty(), "rien avant l'enregistrement");
        });

        assertEquals(List.of("POST /api/billing/admin/notifications/new-lesson " + TOKEN
                + " {\"lessonId\":7,\"classId\":2}"), calls);
    }

    @Test
    void noCallWhenSavingFails() {
        transaction.executeWithoutResult(s -> {
            context.publishEvent(new LessonPublished(7, 2));
            s.setRollbackOnly();
        });

        assertTrue(calls.isEmpty());
    }

    @Test
    void refusalOnlyWritesAWarning(CapturedOutput output) {
        status = 403;

        assertDoesNotThrow(this::publishAndCommit);

        assertTrue(output.getAll().contains("a refusé l'appel (code 403)"));
        assertFalse(output.getAll().contains("jeton-de-test-secret"));
    }

    @Test
    void stoppedBillingOnlyWritesAWarning(CapturedOutput output) {
        billing.stop(0);

        assertDoesNotThrow(this::publishAndCommit);

        assertTrue(output.getAll().contains("injoignable"));
        assertFalse(output.getAll().contains("jeton-de-test-secret"));
    }

    @Test
    void noTokenMeansNoCall(CapturedOutput output) {
        requestWithToken(null);

        assertDoesNotThrow(this::publishAndCommit);

        assertTrue(calls.isEmpty());
        assertTrue(output.getAll().contains("sans jeton"));
    }
}
