package fr.univ_amu.fr.formation.m1info.gla.data.dto;

import fr.univ_amu.fr.formation.m1info.gla.data.ClonableWithNewID;
import fr.univ_amu.fr.formation.m1info.gla.storage.Identifiable;

public record TeacherDTO(Integer id, String name, String surname, String email, String department)
    implements ClonableWithNewID<Integer, TeacherDTO>, Identifiable<Integer> {
    @Override
    public TeacherDTO clone(Integer newID) {
        return new TeacherDTO(newID, this.name, this.surname, this.email, this.department);
    }
}
}
