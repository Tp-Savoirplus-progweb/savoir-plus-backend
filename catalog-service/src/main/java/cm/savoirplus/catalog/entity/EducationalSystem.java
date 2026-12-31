package cm.savoirplus.catalog.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "educational_system",
    schema = "catalogue",
    uniqueConstraints = @UniqueConstraint(columnNames = {"country_id", "name"})
)
public class EducationalSystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    @Column(name = "name", nullable = false, length = 80)
    private String name;

    @Column(name = "name_en", length = 80)
    private String nameEn;

    @OneToMany(mappedBy = "educationalSystem", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @OrderBy("position ASC, id ASC")
    private List<Cycle> cycles = new ArrayList<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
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

    public List<Cycle> getCycles() {
        return cycles;
    }
}

