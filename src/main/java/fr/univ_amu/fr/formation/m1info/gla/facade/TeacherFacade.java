package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.TeacherDTO;

import java.util.List;
import java.util.Optional;

public interface TeacherFacade {
    List<TeacherDTO> getAllTeachers();

    Optional<TeacherDTO> getTeacherById(int id);

    TeacherDTO addTeacher(TeacherDTO teacher);

    void deleteTeacher(int id);
}
