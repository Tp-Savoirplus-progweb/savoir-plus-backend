package cm.savoirplus.catalog.security;

import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import cm.savoirplus.catalog.controller.FileController;
import cm.savoirplus.catalog.controller.LessonController;
import cm.savoirplus.catalog.controller.TaxonomyController;
import cm.savoirplus.catalog.entity.Chapter;
import cm.savoirplus.catalog.entity.Lesson;
import cm.savoirplus.catalog.exception.GlobalExceptionHandler;
import cm.savoirplus.catalog.repository.LessonRepository;
import cm.savoirplus.catalog.repository.SchoolClassRepository;
import cm.savoirplus.catalog.repository.SubjectRepository;
import cm.savoirplus.catalog.service.FileStorageService;
import cm.savoirplus.catalog.service.LessonService;
import cm.savoirplus.catalog.service.TaxonomyService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.Filter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

/**
 * Seul un admin peut modifier le catalogue ou voir les brouillons.
 * La sécurité, les contrôleurs et LessonService sont vrais ; la base et les autres services sont simulés.
 */
@SpringJUnitWebConfig(CatalogProtectionTest.TestConfig.class)
class CatalogProtectionTest {

    private static final String LESSONS = "/api/catalog/lessons";

    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, JwtAuthenticationFilter.class, GlobalExceptionHandler.class,
            LessonController.class, TaxonomyController.class, FileController.class})
    static class TestConfig {
        @Bean LessonRepository lessonRepository() { return Mockito.mock(LessonRepository.class); }
        @Bean TaxonomyService taxonomyService() { return Mockito.mock(TaxonomyService.class); }
        @Bean FileStorageService fileStorageService() { return Mockito.mock(FileStorageService.class); }
        @Bean LessonService lessonService(LessonRepository lessons, TaxonomyService taxonomy,
                ApplicationEventPublisher events) {
            return new LessonService(lessons, taxonomy, Mockito.mock(SchoolClassRepository.class),
                    Mockito.mock(SubjectRepository.class), events);
        }
    }

    @Autowired private WebApplicationContext context;
    @Autowired private LessonRepository lessons;
    @Autowired private TaxonomyService taxonomy;
    @Autowired private FileStorageService files;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();

        reset(lessons, taxonomy, files);
        Lesson published = lesson(1, "publiee");
        Lesson draft = lesson(2, "brouillon");
        when(lessons.findAllByOrderByCreatedAtDescIdDesc()).thenReturn(List.of(published, draft));
        when(lessons.findById(1)).thenReturn(Optional.of(published));
        when(lessons.findById(2)).thenReturn(Optional.of(draft));
        when(lessons.save(any())).thenReturn(draft);
        when(lessons.incrementViewCount(1)).thenReturn(1);
        Chapter chapter = chapter();
        when(taxonomy.findChapter(1)).thenReturn(chapter);
        when(files.store(any(), any())).thenReturn("videos/test.mp4");
    }

    private static Chapter chapter() {
        Chapter chapter = new Chapter();
        chapter.setId(1);
        chapter.setClassId(1);
        chapter.setSubjectId(1);
        chapter.setTitle("Chapitre");
        return chapter;
    }

    private static Lesson lesson(int id, String status) {
        Lesson lesson = Mockito.spy(new Lesson());
        when(lesson.getId()).thenReturn(id);
        lesson.setChapter(chapter());
        lesson.setTitle("Leçon " + id);
        lesson.setStatus(status);
        lesson.setVideoPath("videos/test.mp4");
        return lesson;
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

    private static RequestPostProcessor header(String name, String value) {
        return request -> {
            request.addHeader(name, value);
            return request;
        };
    }

    /** Toutes les façons de modifier le catalogue. */
    private static List<AbstractMockHttpServletRequestBuilder<?>> changes() {
        String lessonJson = "{\"chapterId\":1,\"title\":\"Nouvelle\"}";
        String countryJson = "{\"code\":\"CM\",\"name\":\"Cameroun\"}";
        String classJson = "{\"cycleId\":1,\"name\":\"3e\"}";
        List<AbstractMockHttpServletRequestBuilder<?>> requests = new ArrayList<>();
        requests.add(json(post(LESSONS), lessonJson));
        requests.add(json(put(LESSONS + "/1"), lessonJson));
        requests.add(json(patch(LESSONS + "/2/status"), "{\"status\":\"brouillon\"}"));
        requests.add(delete(LESSONS + "/1"));
        requests.add(multipart("/api/catalog/files/upload")
                .file(new MockMultipartFile("file", "test.mp4", "video/mp4", new byte[] {1})));
        requests.add(json(post("/api/catalog/countries"), countryJson));
        requests.add(json(put("/api/catalog/countries/1"), countryJson));
        requests.add(delete("/api/catalog/countries/1"));
        requests.add(json(post("/api/catalog/classes"), classJson));
        requests.add(delete("/api/catalog/classes/1"));
        return requests;
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test
    void changesWithoutTokenAreRefused() throws Exception {
        for (AbstractMockHttpServletRequestBuilder<?> request : changes()) {
            mvc.perform(request).andExpect(status().isForbidden());
        }
        verifyNoInteractions(lessons, taxonomy, files);
    }

    @Test
    void changesByStudentAreRefused() throws Exception {
        for (AbstractMockHttpServletRequestBuilder<?> request : changes()) {
            mvc.perform(request.header("Authorization", bearer("eleve"))).andExpect(status().isForbidden());
        }
        verifyNoInteractions(lessons, taxonomy, files);
    }

    @Test
    void changesByAdminAreAccepted() throws Exception {
        for (AbstractMockHttpServletRequestBuilder<?> request : changes()) {
            var result = mvc.perform(request.header("Authorization", bearer("admin")))
                    .andReturn();
            int code = result.getResponse().getStatus();
            assertEquals(2, code / 100, result.getRequest().getMethod() + " " + result.getRequest().getRequestURI() + " : " + code + " " + result.getResolvedException());
        }
    }

    @Test
    void readingAndCountingAViewNeedNoToken() throws Exception {
        mvc.perform(get(LESSONS)).andExpect(status().isOk());
        mvc.perform(get(LESSONS + "/1")).andExpect(status().isOk());
        mvc.perform(get("/api/catalog/countries")).andExpect(status().isOk());
        mvc.perform(post(LESSONS + "/1/views")).andExpect(status().isOk());
    }

    @Test
    void visitorDoesNotSeeDrafts() throws Exception {
        assertDraftsHidden(request -> request);
    }

    @Test
    void studentDoesNotSeeDrafts() throws Exception {
        assertDraftsHidden(header("Authorization", bearer("eleve")));
    }

    @Test
    void roleHeaderDoesNotShowDrafts() throws Exception {
        assertDraftsHidden(header("X-User-Role", "admin"));
    }

    @Test
    void adminSeesDraftsOnlyWhenAsked() throws Exception {
        String admin = bearer("admin");
        mvc.perform(get(LESSONS + "?admin=true").header("Authorization", admin))
                .andExpect(jsonPath("$[*].id", contains(1, 2)));
        mvc.perform(get(LESSONS + "/2?admin=true").header("Authorization", admin))
                .andExpect(status().isOk());
        mvc.perform(get(LESSONS).header("Authorization", admin))
                .andExpect(jsonPath("$[*].id", contains(1)));
        mvc.perform(get(LESSONS + "/2").header("Authorization", admin))
                .andExpect(status().isNotFound());
    }

    /** Même réponse que pour un élève : la liste sans brouillon, et « introuvable » pour un brouillon. */
    private void assertDraftsHidden(RequestPostProcessor who) throws Exception {
        mvc.perform(get(LESSONS + "?admin=true").with(who))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(1)));
        mvc.perform(get(LESSONS + "?admin=true&status=brouillon").with(who))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mvc.perform(get(LESSONS + "/2?admin=true").with(who)).andExpect(status().isNotFound());
    }
}
