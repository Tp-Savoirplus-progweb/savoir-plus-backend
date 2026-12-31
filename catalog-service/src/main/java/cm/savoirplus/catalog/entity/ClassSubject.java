package cm.savoirplus.catalog.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "class_subject", schema = "catalogue")
public class ClassSubject {

    @EmbeddedId
    private ClassSubjectId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("classId")
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("subjectId")
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    public ClassSubject() {
    }

    public ClassSubject(SchoolClass schoolClass, Subject subject) {
        this.id = new ClassSubjectId(schoolClass.getId(), subject.getId());
        this.schoolClass = schoolClass;
        this.subject = subject;
    }

    public ClassSubjectId getId() {
        return id;
    }

    public void setId(ClassSubjectId id) {
        this.id = id;
    }

    public SchoolClass getSchoolClass() {
        return schoolClass;
    }

    public void setSchoolClass(SchoolClass schoolClass) {
        this.schoolClass = schoolClass;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }
}

