package cm.savoirplus.catalog.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import cm.savoirplus.catalog.dto.TaxonomyDtos.*;
import cm.savoirplus.catalog.entity.*;
import cm.savoirplus.catalog.exception.ConflictException;
import cm.savoirplus.catalog.repository.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaxonomyServiceTest {

    @Mock private CountryRepository countryRepository;
    @Mock private EducationalSystemRepository systemRepository;
    @Mock private CycleRepository cycleRepository;
    @Mock private SchoolClassRepository classRepository;
    @Mock private SubjectRepository subjectRepository;
    @Mock private ClassSubjectRepository classSubjectRepository;
    @Mock private ChapterRepository chapterRepository;
    @Mock private LessonRepository lessonRepository;

    @InjectMocks
    private TaxonomyService taxonomyService;

    @Test
    void createCountry_normalizesCodeAndSaves() {
        when(countryRepository.existsByCodeIgnoreCase("CM")).thenReturn(false);
        when(countryRepository.save(any(Country.class))).thenAnswer(inv -> {
            Country c = inv.getArgument(0);
            c.setId(1);
            return c;
        });

        CountryResponse res = taxonomyService.createCountry(new CountryRequest("cm", "Cameroun", "Cameroon"));

        assertEquals(1, res.id());
        assertEquals("CM", res.code());
        assertEquals("Cameroun", res.name());
    }

    @Test
    void createCountry_duplicateCodeThrowsConflict() {
        when(countryRepository.existsByCodeIgnoreCase("CM")).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> taxonomyService.createCountry(new CountryRequest("cm", "Cameroun", "Cameroon")));
    }

    @Test
    void deleteChapter_deletesExistingChapter() {
        Chapter ch = new Chapter();
        ch.setId(5);
        ch.setTitle("Pythagore");
        when(chapterRepository.findById(5)).thenReturn(Optional.of(ch));

        taxonomyService.deleteChapter(5);

        verify(chapterRepository).delete(ch);
    }
}

