package cm.savoirplus.catalog.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "cycle",
    schema = "catalogue",
    uniqueConstraints = @UniqueConstraint(columnNames = {"educational_system_id", "name"})
)
public class Cycle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "educational_system_id", nullable = false)
    private EducationalSystem educationalSystem;

    @Column(name = "name", nullable = false, length = 80)
    private String name;

    @Column(name = "name_en", length = 80)
    private String nameEn;

    @Column(name = "position", nullable = false)
    private Integer position = 0;

    @OneToMany(mappedBy = "cycle", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @OrderBy("position ASC, id ASC")
    private List<SchoolClass> classes = new ArrayList<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public EducationalSystem getEducationalSystem() {
        return educationalSystem;
    }

    public void setEducationalSystem(EducationalSystem educationalSystem) {
        this.educationalSystem = educationalSystem;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public List<SchoolClass> getClasses() {
        return classes;
    }
}

