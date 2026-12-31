package cm.savoirplus.catalog.service;

import cm.savoirplus.catalog.dto.TaxonomyDtos.*;
import cm.savoirplus.catalog.entity.*;
import cm.savoirplus.catalog.exception.ConflictException;
import cm.savoirplus.catalog.exception.ResourceNotFoundException;
import cm.savoirplus.catalog.repository.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TaxonomyService {

    private final CountryRepository countryRepository;
    private final EducationalSystemRepository systemRepository;
    private final CycleRepository cycleRepository;
    private final SchoolClassRepository classRepository;
    private final SubjectRepository subjectRepository;
    private final ClassSubjectRepository classSubjectRepository;
    private final ChapterRepository chapterRepository;
    private final LessonRepository lessonRepository;

    public TaxonomyService(
            CountryRepository countryRepository,
            EducationalSystemRepository systemRepository,
            CycleRepository cycleRepository,
            SchoolClassRepository classRepository,
            SubjectRepository subjectRepository,
            ClassSubjectRepository classSubjectRepository,
            ChapterRepository chapterRepository,
            LessonRepository lessonRepository) {
        this.countryRepository = countryRepository;
        this.systemRepository = systemRepository;
        this.cycleRepository = cycleRepository;
        this.classRepository = classRepository;
        this.subjectRepository = subjectRepository;
        this.classSubjectRepository = classSubjectRepository;
        this.chapterRepository = chapterRepository;
        this.lessonRepository = lessonRepository;
    }

    // --- Pays ---

    @Transactional(readOnly = true)
    public List<CountryResponse> listCountries() {
        return countryRepository.findAllByOrderByNameAsc().stream()
                .map(this::toCountryResponse)
                .toList();
    }

    public CountryResponse createCountry(CountryRequest req) {
        String code = req.code().trim().toUpperCase();
        if (countryRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Un pays avec le code '" + code + "' existe déjà.");
        }
        Country country = new Country();
        country.setCode(code);
        country.setName(req.name().trim());
        country.setNameEn(trimOrNull(req.nameEn()));
        return toCountryResponse(countryRepository.save(country));
    }

    public CountryResponse updateCountry(Integer id, CountryRequest req) {
        Country country = findCountry(id);
        String code = req.code().trim().toUpperCase();
        if (!country.getCode().equalsIgnoreCase(code) && countryRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Un pays avec le code '" + code + "' existe déjà.");
        }
        country.setCode(code);
        country.setName(req.name().trim());
        country.setNameEn(trimOrNull(req.nameEn()));
        return toCountryResponse(countryRepository.save(country));
    }

    public void deleteCountry(Integer id) {
        Country country = findCountry(id);
        countryRepository.delete(country);
    }

    // --- Systèmes éducatifs ---

    @Transactional(readOnly = true)
    public List<SystemResponse> listSystems(Integer countryId) {
        List<EducationalSystem> items = countryId != null
                ? systemRepository.findByCountryIdOrderByNameAsc(countryId)
                : systemRepository.findAllByOrderByCountryIdAscNameAsc();
        return items.stream().map(this::toSystemResponse).toList();
    }

    public SystemResponse createSystem(SystemRequest req) {
        Country country = findCountry(req.countryId());
        String name = req.name().trim();
        if (systemRepository.existsByCountryIdAndNameIgnoreCase(country.getId(), name)) {
            throw new ConflictException("Le système '" + name + "' existe déjà pour ce pays.");
        }
        EducationalSystem system = new EducationalSystem();
        system.setCountry(country);
        system.setName(name);
        system.setNameEn(trimOrNull(req.nameEn()));
        return toSystemResponse(systemRepository.save(system));
    }

    public SystemResponse updateSystem(Integer id, SystemRequest req) {
        EducationalSystem system = findSystem(id);
        Country country = findCountry(req.countryId());
        String name = req.name().trim();
        boolean changed = !system.getCountry().getId().equals(country.getId())
                || !system.getName().equalsIgnoreCase(name);
        if (changed && systemRepository.existsByCountryIdAndNameIgnoreCase(country.getId(), name)) {
            throw new ConflictException("Le système '" + name + "' existe déjà pour ce pays.");
        }
        system.setCountry(country);
        system.setName(name);
        system.setNameEn(trimOrNull(req.nameEn()));
        return toSystemResponse(systemRepository.save(system));
    }

    public void deleteSystem(Integer id) {
        systemRepository.delete(findSystem(id));
    }

    // --- Cycles ---

    @Transactional(readOnly = true)
    public List<CycleResponse> listCycles(Integer educationalSystemId) {
        List<Cycle> items = educationalSystemId != null
                ? cycleRepository.findByEducationalSystemIdOrderByPositionAscIdAsc(educationalSystemId)
                : cycleRepository.findAllByOrderByEducationalSystemIdAscPositionAscIdAsc();
        return items.stream().map(this::toCycleResponse).toList();
    }

    public CycleResponse createCycle(CycleRequest req) {
        EducationalSystem system = findSystem(req.educationalSystemId());
        String name = req.name().trim();
        if (cycleRepository.existsByEducationalSystemIdAndNameIgnoreCase(system.getId(), name)) {
            throw new ConflictException("Le cycle '" + name + "' existe déjà pour ce système.");
        }
        Cycle cycle = new Cycle();
        cycle.setEducationalSystem(system);
        cycle.setName(name);
        cycle.setNameEn(trimOrNull(req.nameEn()));
        cycle.setPosition(req.position() != null ? req.position() : 0);
        return toCycleResponse(cycleRepository.save(cycle));
    }

    public CycleResponse updateCycle(Integer id, CycleRequest req) {
        Cycle cycle = findCycle(id);
        EducationalSystem system = findSystem(req.educationalSystemId());
        String name = req.name().trim();
        boolean changed = !cycle.getEducationalSystem().getId().equals(system.getId())
                || !cycle.getName().equalsIgnoreCase(name);
        if (changed && cycleRepository.existsByEducationalSystemIdAndNameIgnoreCase(system.getId(), name)) {
            throw new ConflictException("Le cycle '" + name + "' existe déjà pour ce système.");
        }
        cycle.setEducationalSystem(system);
        cycle.setName(name);
        cycle.setNameEn(trimOrNull(req.nameEn()));
        if (req.position() != null) cycle.setPosition(req.position());
        return toCycleResponse(cycleRepository.save(cycle));
    }

    public void deleteCycle(Integer id) {
        cycleRepository.delete(findCycle(id));
    }

    // --- Classes ---

    @Transactional(readOnly = true)
    public List<ClassResponse> listClasses(Integer cycleId) {
        List<SchoolClass> items = cycleId != null
                ? classRepository.findByCycleIdOrderByPositionAscIdAsc(cycleId)
                : classRepository.findAllByOrderByCycleIdAscPositionAscIdAsc();
        return items.stream().map(this::toClassResponse).toList();
    }

    public ClassResponse createClass(ClassRequest req) {
        Cycle cycle = findCycle(req.cycleId());
        String name = req.name().trim();
        if (classRepository.existsByCycleIdAndNameIgnoreCase(cycle.getId(), name)) {
            throw new ConflictException("La classe '" + name + "' existe déjà pour ce cycle.");
        }
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setCycle(cycle);
        schoolClass.setName(name);
        schoolClass.setNameEn(trimOrNull(req.nameEn()));
        schoolClass.setPosition(req.position() != null ? req.position() : 0);
        return toClassResponse(classRepository.save(schoolClass));
    }

    public ClassResponse updateClass(Integer id, ClassRequest req) {
        SchoolClass schoolClass = findClass(id);
        Cycle cycle = findCycle(req.cycleId());
        String name = req.name().trim();
        boolean changed = !schoolClass.getCycle().getId().equals(cycle.getId())
                || !schoolClass.getName().equalsIgnoreCase(name);
        if (changed && classRepository.existsByCycleIdAndNameIgnoreCase(cycle.getId(), name)) {
            throw new ConflictException("La classe '" + name + "' existe déjà pour ce cycle.");
        }
        schoolClass.setCycle(cycle);
        schoolClass.setName(name);
        schoolClass.setNameEn(trimOrNull(req.nameEn()));
        if (req.position() != null) schoolClass.setPosition(req.position());
        return toClassResponse(classRepository.save(schoolClass));
    }

    public void deleteClass(Integer id) {
        classRepository.delete(findClass(id));
    }

    // --- Matières ---

    @Transactional(readOnly = true)
    public List<SubjectResponse> listSubjects(Integer classId) {
        if (classId != null) {
            return classSubjectRepository.findByIdClassId(classId).stream()
                    .map(cs -> toSubjectResponse(cs.getSubject()))
                    .toList();
        }
        return subjectRepository.findAllByOrderByNameAsc().stream()
                .map(this::toSubjectResponse)
                .toList();
    }

    public SubjectResponse createSubject(SubjectRequest req) {
        String name = req.name().trim();
        if (subjectRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("La matière '" + name + "' existe déjà.");
        }
        Subject subject = new Subject();
        subject.setName(name);
        subject.setNameEn(trimOrNull(req.nameEn()));
        subject.setColorHex(req.colorHex() != null ? req.colorHex() : "#2A5CAA");
        return toSubjectResponse(subjectRepository.save(subject));
    }

    public SubjectResponse updateSubject(Integer id, SubjectRequest req) {
        Subject subject = findSubject(id);
        String name = req.name().trim();
        if (!subject.getName().equalsIgnoreCase(name) && subjectRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("La matière '" + name + "' existe déjà.");
        }
        subject.setName(name);
        subject.setNameEn(trimOrNull(req.nameEn()));
        if (req.colorHex() != null) subject.setColorHex(req.colorHex());
        return toSubjectResponse(subjectRepository.save(subject));
    }

    public void deleteSubject(Integer id) {
        subjectRepository.delete(findSubject(id));
    }

    public void linkSubjectToClass(Integer classId, Integer subjectId) {
        if (!classSubjectRepository.existsByIdClassIdAndIdSubjectId(classId, subjectId)) {
            SchoolClass schoolClass = findClass(classId);
            Subject subject = findSubject(subjectId);
            classSubjectRepository.save(new ClassSubject(schoolClass, subject));
        }
    }

    public void unlinkSubjectFromClass(Integer classId, Integer subjectId) {
        classSubjectRepository.deleteByIdClassIdAndIdSubjectId(classId, subjectId);
    }

    // --- Chapitres ---

    @Transactional(readOnly = true)
    public List<ChapterResponse> listChapters(Integer classId, Integer subjectId) {
        List<Chapter> chapters;
        if (classId != null && subjectId != null) {
            chapters = chapterRepository.findByClassIdAndSubjectIdOrderByPositionAscIdAsc(classId, subjectId);
        } else if (classId != null) {
            chapters = chapterRepository.findByClassIdOrderBySubjectIdAscPositionAscIdAsc(classId);
        } else {
            chapters = chapterRepository.findAllByOrderByClassIdAscSubjectIdAscPositionAscIdAsc();
        }
        return chapters.stream().map(this::toChapterResponse).toList();
    }

    @Transactional(readOnly = true)
    public ChapterResponse getChapter(Integer id) {
        return toChapterResponse(findChapter(id));
    }

    public ChapterResponse createChapter(ChapterRequest req) {
        linkSubjectToClass(req.classId(), req.subjectId());
        String title = req.title().trim();
        if (chapterRepository.existsByClassIdAndSubjectIdAndTitleIgnoreCase(req.classId(), req.subjectId(), title)) {
            throw new ConflictException("Le chapitre '" + title + "' existe déjà pour cette classe et cette matière.");
        }
        Chapter chapter = new Chapter();
        chapter.setClassId(req.classId());
        chapter.setSubjectId(req.subjectId());
        chapter.setTitle(title);
        chapter.setPosition(req.position() != null ? req.position() : 0);
        return toChapterResponse(chapterRepository.save(chapter));
    }

    public ChapterResponse updateChapter(Integer id, ChapterRequest req) {
        Chapter chapter = findChapter(id);
        linkSubjectToClass(req.classId(), req.subjectId());
        String title = req.title().trim();
        boolean changed = !chapter.getClassId().equals(req.classId())
                || !chapter.getSubjectId().equals(req.subjectId())
                || !chapter.getTitle().equalsIgnoreCase(title);
        if (changed && chapterRepository.existsByClassIdAndSubjectIdAndTitleIgnoreCase(
                req.classId(), req.subjectId(), title)) {
            throw new ConflictException("Le chapitre '" + title + "' existe déjà pour cette classe et cette matière.");
        }
        chapter.setClassId(req.classId());
        chapter.setSubjectId(req.subjectId());
        chapter.setTitle(title);
        if (req.position() != null) chapter.setPosition(req.position());
        return toChapterResponse(chapterRepository.save(chapter));
    }

    public void deleteChapter(Integer id) {
        chapterRepository.delete(findChapter(id));
    }

    // --- Helpers ---

    private Country findCountry(Integer id) {
        return countryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pays introuvable : " + id));
    }

    private EducationalSystem findSystem(Integer id) {
        return systemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Système éducatif introuvable : " + id));
    }

    private Cycle findCycle(Integer id) {
        return cycleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cycle introuvable : " + id));
    }

    public SchoolClass findClass(Integer id) {
        return classRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Classe introuvable : " + id));
    }

    public Subject findSubject(Integer id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matière introuvable : " + id));
    }

    public Chapter findChapter(Integer id) {
        return chapterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chapitre introuvable : " + id));
    }

    private CountryResponse toCountryResponse(Country c) {
        return new CountryResponse(c.getId(), c.getCode(), c.getName(), c.getNameEn(), c.getSystems().size());
    }

    private SystemResponse toSystemResponse(EducationalSystem s) {
        return new SystemResponse(
                s.getId(),
                s.getCountry().getId(),
                s.getCountry().getName(),
                s.getName(),
                s.getNameEn(),
                s.getCycles().size()
        );
    }

    private CycleResponse toCycleResponse(Cycle c) {
        return new CycleResponse(
                c.getId(),
                c.getEducationalSystem().getId(),
                c.getEducationalSystem().getName(),
                c.getName(),
                c.getNameEn(),
                c.getPosition(),
                c.getClasses().size()
        );
    }

    private ClassResponse toClassResponse(SchoolClass c) {
        return new ClassResponse(
                c.getId(),
                c.getCycle().getId(),
                c.getCycle().getName(),
                c.getName(),
                c.getNameEn(),
                c.getPosition(),
                lessonRepository.countByClassId(c.getId())
        );
    }

    private SubjectResponse toSubjectResponse(Subject s) {
        return new SubjectResponse(
                s.getId(),
                s.getName(),
                s.getNameEn(),
                s.getColorHex(),
                lessonRepository.countBySubjectId(s.getId())
        );
    }

    private ChapterResponse toChapterResponse(Chapter ch) {
        String className = classRepository.findById(ch.getClassId()).map(SchoolClass::getName).orElse("");
        String subjectName = subjectRepository.findById(ch.getSubjectId()).map(Subject::getName).orElse("");
        long total = lessonRepository.countByChapterId(ch.getId());
        long published = lessonRepository.countByChapterIdAndStatus(ch.getId(), "publiee");
        return new ChapterResponse(
                ch.getId(),
                ch.getClassId(),
                className,
                ch.getSubjectId(),
                subjectName,
                ch.getTitle(),
                ch.getPosition(),
                total,
                published,
                total - published
        );
    }

    private String trimOrNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

