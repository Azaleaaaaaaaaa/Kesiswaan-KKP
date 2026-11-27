package id.sch.smktanjungpriok2.kesiswaan.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entitas master jenis pelanggaran tata tertib sekolah.
 */
public class ViolationType implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private int points;
    private SeverityLevel severityLevel;
    private String category;

    public ViolationType() {
        this.severityLevel = SeverityLevel.RINGAN;
    }

    public ViolationType(int id, String name, int points, SeverityLevel severityLevel, String category) {
        this.id = id;
        this.name = name;
        this.points = points;
        this.severityLevel = severityLevel != null ? severityLevel : SeverityLevel.RINGAN;
        this.category = category;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public SeverityLevel getSeverityLevel() {
        return severityLevel;
    }

    public void setSeverityLevel(SeverityLevel severityLevel) {
        this.severityLevel = severityLevel != null ? severityLevel : SeverityLevel.RINGAN;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return name + " (" + points + " Poin - " + severityLevel.getDisplayName() + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ViolationType that = (ViolationType) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
