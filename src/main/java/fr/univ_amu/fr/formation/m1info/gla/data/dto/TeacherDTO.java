package fr.univ_amu.fr.formation.m1info.gla.data.dto;

import fr.univ_amu.fr.formation.m1info.gla.data.ClonableWithNewID;
import fr.univ_amu.fr.formation.m1info.gla.storage.Identifiable;
import fr.univ_amu.fr.formation.m1info.gla.storage.VersionedEntity;

public record TeacherDTO(Integer id, String name, String surname, long version)
    implements ClonableWithNewID<Integer, TeacherDTO>, Identifiable<Integer>, VersionedEntity<TeacherDTO> {

    public TeacherDTO(Integer id, String name, String surname) {
        this(id, name, surname, 0L);
    }

    @Override
    public TeacherDTO clone(Integer newID) {
        return new TeacherDTO(newID, this.name, this.surname, this.version);
    }

    @Override
    public TeacherDTO withVersion(long newVersion) {
        return new TeacherDTO(this.id, this.name, this.surname, newVersion);
    }
}
