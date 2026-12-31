package cm.savoirplus.catalog.controller;

import cm.savoirplus.catalog.dto.TaxonomyDtos.*;
import cm.savoirplus.catalog.service.TaxonomyService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/catalogue")
public class TaxonomyController {

    private final TaxonomyService taxonomyService;

    public TaxonomyController(TaxonomyService taxonomyService) {
        this.taxonomyService = taxonomyService;
    }

    // --- Pays ---

    @GetMapping("/pays")
    public List<CountryResponse> listCountries() {
        return taxonomyService.listCountries();
    }

    @PostMapping("/pays")
    @ResponseStatus(HttpStatus.CREATED)
    public CountryResponse createCountry(@Valid @RequestBody CountryRequest req) {
        return taxonomyService.createCountry(req);
    }

    @PutMapping("/pays/{id}")
    public CountryResponse updateCountry(@PathVariable Integer id, @Valid @RequestBody CountryRequest req) {
        return taxonomyService.updateCountry(id, req);
    }

    @DeleteMapping("/pays/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCountry(@PathVariable Integer id) {
        taxonomyService.deleteCountry(id);
    }

    // --- Systèmes éducatifs ---

    @GetMapping("/systemes")
    public List<SystemResponse> listSystems(@RequestParam(required = false) Integer paysId) {
        return taxonomyService.listSystems(paysId);
    }

    @PostMapping("/systemes")
    @ResponseStatus(HttpStatus.CREATED)
    public SystemResponse createSystem(@Valid @RequestBody SystemRequest req) {
        return taxonomyService.createSystem(req);
    }

    @PutMapping("/systemes/{id}")
    public SystemResponse updateSystem(@PathVariable Integer id, @Valid @RequestBody SystemRequest req) {
        return taxonomyService.updateSystem(id, req);
    }

    @DeleteMapping("/systemes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSystem(@PathVariable Integer id) {
        taxonomyService.deleteSystem(id);
    }

    // --- Cycles ---

    @GetMapping("/cycles")
    public List<CycleResponse> listCycles(@RequestParam(required = false) Integer systemeId) {
        return taxonomyService.listCycles(systemeId);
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

    @GetMapping("/matieres")
    public List<SubjectResponse> listSubjects(@RequestParam(required = false) Integer classeId) {
        return taxonomyService.listSubjects(classeId);
    }

    @PostMapping("/matieres")
    @ResponseStatus(HttpStatus.CREATED)
    public SubjectResponse createSubject(@Valid @RequestBody SubjectRequest req) {
        return taxonomyService.createSubject(req);
    }

    @PutMapping("/matieres/{id}")
    public SubjectResponse updateSubject(@PathVariable Integer id, @Valid @RequestBody SubjectRequest req) {
        return taxonomyService.updateSubject(id, req);
    }

    @DeleteMapping("/matieres/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSubject(@PathVariable Integer id) {
        taxonomyService.deleteSubject(id);
    }

    @PostMapping("/classes/{classeId}/matieres/{matiereId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void linkSubjectToClass(@PathVariable Integer classeId, @PathVariable Integer matiereId) {
        taxonomyService.linkSubjectToClass(classeId, matiereId);
    }

    @DeleteMapping("/classes/{classeId}/matieres/{matiereId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlinkSubjectFromClass(@PathVariable Integer classeId, @PathVariable Integer matiereId) {
        taxonomyService.unlinkSubjectFromClass(classeId, matiereId);
    }

    // --- Chapitres ---

    @GetMapping("/chapitres")
    public List<ChapterResponse> listChapters(
            @RequestParam(required = false) Integer classeId,
            @RequestParam(required = false) Integer matiereId) {
        return taxonomyService.listChapters(classeId, matiereId);
    }

    @GetMapping("/chapitres/{id}")
    public ChapterResponse getChapter(@PathVariable Integer id) {
        return taxonomyService.getChapter(id);
    }

    @PostMapping("/chapitres")
    @ResponseStatus(HttpStatus.CREATED)
    public ChapterResponse createChapter(@Valid @RequestBody ChapterRequest req) {
        return taxonomyService.createChapter(req);
    }

    @PutMapping("/chapitres/{id}")
    public ChapterResponse updateChapter(@PathVariable Integer id, @Valid @RequestBody ChapterRequest req) {
        return taxonomyService.updateChapter(id, req);
    }

    @DeleteMapping("/chapitres/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteChapter(@PathVariable Integer id) {
        taxonomyService.deleteChapter(id);
    }
}

