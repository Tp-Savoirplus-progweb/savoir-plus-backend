package cm.savoirplus.catalog.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "class",
    schema = "catalogue",
    uniqueConstraints = @UniqueConstraint(columnNames = {"cycle_id", "name"})
)
public class SchoolClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cycle_id", nullable = false)
    private Cycle cycle;

    @Column(name = "name", nullable = false, length = 40)
    private String name;

    @Column(name = "name_en", length = 40)
    private String nameEn;

    @Column(name = "position", nullable = false)
    private Integer position = 0;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Cycle getCycle() {
        return cycle;
    }

    public void setCycle(Cycle cycle) {
        this.cycle = cycle;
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
}

