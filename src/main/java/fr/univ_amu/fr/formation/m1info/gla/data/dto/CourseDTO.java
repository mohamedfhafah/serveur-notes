package fr.univ_amu.fr.formation.m1info.gla.data.dto;

import fr.univ_amu.fr.formation.m1info.gla.data.ClonableWithNewID;
import fr.univ_amu.fr.formation.m1info.gla.storage.Identifiable;
import fr.univ_amu.fr.formation.m1info.gla.storage.VersionedEntity;

public record CourseDTO(Integer id, String name, String description, int credits,
                        String formula, Integer supervisorId, long version)
        implements ClonableWithNewID<Integer, CourseDTO>, Identifiable<Integer>, VersionedEntity<CourseDTO> {

    public CourseDTO(Integer id, String name, String description, int credits,
                     String formula, Integer supervisorId) {
        this(id, name, description, credits, formula, supervisorId, 0L);
    }

    @Override
    public CourseDTO clone(Integer newID) {
        return new CourseDTO(newID, this.name, this.description, this.credits, this.formula, this.supervisorId, this.version);
    }

    @Override
    public CourseDTO withVersion(long newVersion) {
        return new CourseDTO(this.id, this.name, this.description, this.credits, this.formula, this.supervisorId, newVersion);
    }
}
