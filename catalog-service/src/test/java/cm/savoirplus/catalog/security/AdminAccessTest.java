package cm.savoirplus.catalog.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import cm.savoirplus.catalog.config.CorsConfig;
import cm.savoirplus.catalog.controller.AdminStatisticsController;
import cm.savoirplus.catalog.controller.LessonController;
import cm.savoirplus.catalog.service.LessonService;
import cm.savoirplus.catalog.service.StatisticsService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.Filter;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

/** Vérifie qui a le droit d'entrer. La sécurité est vraie, les services sont simulés. */
@SpringJUnitWebConfig(AdminAccessTest.TestConfig.class)
class AdminAccessTest {

    private static final String ADMIN_URL = "/api/catalogue/admin/statistiques";

    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, JwtAuthenticationFilter.class, CorsConfig.class,
            AdminStatisticsController.class, LessonController.class})
    static class TestConfig {
        @Bean StatisticsService statisticsService() { return Mockito.mock(StatisticsService.class); }
        @Bean LessonService lessonService() { return Mockito.mock(LessonService.class); }
    }

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    /** Un jeton de test, signé avec la clé publique de développement. */
    private String bearer(String role) {
        byte[] secret = "secret-local-dev-a-changer-en-au-moins-32-caracteres".getBytes(StandardCharsets.UTF_8);
        return "Bearer " + Jwts.builder()
                .subject("1")
                .claim("role", role)
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(secret))
                .compact();
    }

    @Test
    void withoutTokenIsRefused() throws Exception {
        mvc.perform(get(ADMIN_URL)).andExpect(status().isForbidden());
    }

    @Test
    void studentIsRefused() throws Exception {
        mvc.perform(get(ADMIN_URL).header("Authorization", bearer("eleve"))).andExpect(status().isForbidden());
    }

    @Test
    void invalidTokenIsRefused() throws Exception {
        mvc.perform(get(ADMIN_URL).header("Authorization", "Bearer faux")).andExpect(status().isForbidden());
    }

    @Test
    void adminIsAccepted() throws Exception {
        mvc.perform(get(ADMIN_URL).header("Authorization", bearer("admin"))).andExpect(status().isOk());
    }

    @Test
    void existingRoutesStayOpen() throws Exception {
        mvc.perform(get("/api/catalogue/lecons")).andExpect(status().isOk());
        mvc.perform(post("/api/catalogue/lecons/1/vues")).andExpect(status().isOk());
    }

    @Test
    void corsStillWorks() throws Exception {
        // La « question préalable » du navigateur, envoyée sans jeton.
        mvc.perform(options(ADMIN_URL)
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
        mvc.perform(get("/api/catalogue/lecons").header("Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    }
}
