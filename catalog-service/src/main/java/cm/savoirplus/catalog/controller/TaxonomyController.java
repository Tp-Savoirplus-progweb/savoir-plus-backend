package cm.savoirplus.catalog.controller;

import cm.savoirplus.catalog.dto.TaxonomyDtos.*;
import cm.savoirplus.catalog.service.TaxonomyService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/catalog")
public class TaxonomyController {

    private final TaxonomyService taxonomyService;

    public TaxonomyController(TaxonomyService taxonomyService) {
        this.taxonomyService = taxonomyService;
    }

    // --- Pays ---

    @GetMapping("/countries")
    public List<CountryResponse> listCountries() {
        return taxonomyService.listCountries();
    }

    @PostMapping("/countries")
    @ResponseStatus(HttpStatus.CREATED)
    public CountryResponse createCountry(@Valid @RequestBody CountryRequest req) {
        return taxonomyService.createCountry(req);
    }

    @PutMapping("/countries/{id}")
    public CountryResponse updateCountry(@PathVariable Integer id, @Valid @RequestBody CountryRequest req) {
        return taxonomyService.updateCountry(id, req);
    }

    @DeleteMapping("/countries/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCountry(@PathVariable Integer id) {
        taxonomyService.deleteCountry(id);
    }

    // --- Systèmes éducatifs ---

    @GetMapping("/systems")
    public List<SystemResponse> listSystems(@RequestParam(required = false) Integer countryId) {
        return taxonomyService.listSystems(countryId);
    }

    @PostMapping("/systems")
    @ResponseStatus(HttpStatus.CREATED)
    public SystemResponse createSystem(@Valid @RequestBody SystemRequest req) {
        return taxonomyService.createSystem(req);
    }

    @PutMapping("/systems/{id}")
    public SystemResponse updateSystem(@PathVariable Integer id, @Valid @RequestBody SystemRequest req) {
        return taxonomyService.updateSystem(id, req);
    }

    @DeleteMapping("/systems/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSystem(@PathVariable Integer id) {
        taxonomyService.deleteSystem(id);
    }

    // --- Cycles ---

    @GetMapping("/cycles")
    public List<CycleResponse> listCycles(@RequestParam(required = false) Integer systemId) {
        return taxonomyService.listCycles(systemId);
    }

    @PostMapping("/cycles")
    @ResponseStatus(HttpStatus.CREATED)
    public CycleResponse createCycle(@Valid @RequestBody CycleRequest req) {
        return taxonomyService.createCycle(req);
    }

    @PutMapping("/cycles/{id}")
    public CycleResponse updateCycle(@PathVariable Integer id, @Valid @RequestBody CycleRequest req) {
        return taxonomyService.updateCycle(id, req);
    }

    @DeleteMapping("/cycles/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCycle(@PathVariable Integer id) {
        taxonomyService.deleteCycle(id);
    }

    // --- Classes ---

    @GetMapping("/classes")
    public List<ClassResponse> listClasses(@RequestParam(required = false) Integer cycleId) {
        return taxonomyService.listClasses(cycleId);
    }

    @PostMapping("/classes")
    @ResponseStatus(HttpStatus.CREATED)
    public ClassResponse createClass(@Valid @RequestBody ClassRequest req) {
        return taxonomyService.createClass(req);
    }

    @PutMapping("/classes/{id}")
    public ClassResponse updateClass(@PathVariable Integer id, @Valid @RequestBody ClassRequest req) {
        return taxonomyService.updateClass(id, req);
    }

    @DeleteMapping("/classes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClass(@PathVariable Integer id) {
        taxonomyService.deleteClass(id);
    }

    // --- Matières ---

    @GetMapping("/subjects")
    public List<SubjectResponse> listSubjects(@RequestParam(required = false) Integer classId) {
        return taxonomyService.listSubjects(classId);
    }

    @PostMapping("/subjects")
    @ResponseStatus(HttpStatus.CREATED)
    public SubjectResponse createSubject(@Valid @RequestBody SubjectRequest req) {
        return taxonomyService.createSubject(req);
    }

    @PutMapping("/subjects/{id}")
    public SubjectResponse updateSubject(@PathVariable Integer id, @Valid @RequestBody SubjectRequest req) {
        return taxonomyService.updateSubject(id, req);
    }

    @DeleteMapping("/subjects/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSubject(@PathVariable Integer id) {
        taxonomyService.deleteSubject(id);
    }

    @PostMapping("/classes/{classId}/subjects/{subjectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void linkSubjectToClass(@PathVariable Integer classId, @PathVariable Integer subjectId) {
        taxonomyService.linkSubjectToClass(classId, subjectId);
    }

    @DeleteMapping("/classes/{classId}/subjects/{subjectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlinkSubjectFromClass(@PathVariable Integer classId, @PathVariable Integer subjectId) {
        taxonomyService.unlinkSubjectFromClass(classId, subjectId);
    }

    // --- Chapitres ---

    @GetMapping("/chapters")
    public List<ChapterResponse> listChapters(
            @RequestParam(required = false) Integer classId,
            @RequestParam(required = false) Integer subjectId) {
        return taxonomyService.listChapters(classId, subjectId);
    }

    @GetMapping("/chapters/{id}")
    public ChapterResponse getChapter(@PathVariable Integer id) {
        return taxonomyService.getChapter(id);
    }

    @PostMapping("/chapters")
    @ResponseStatus(HttpStatus.CREATED)
    public ChapterResponse createChapter(@Valid @RequestBody ChapterRequest req) {
        return taxonomyService.createChapter(req);
    }

    @PutMapping("/chapters/{id}")
    public ChapterResponse updateChapter(@PathVariable Integer id, @Valid @RequestBody ChapterRequest req) {
        return taxonomyService.updateChapter(id, req);
    }

    @DeleteMapping("/chapters/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteChapter(@PathVariable Integer id) {
        taxonomyService.deleteChapter(id);
    }
}

