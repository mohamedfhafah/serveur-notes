package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.TeacherDTO;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class TeacherFacadeImpl implements TeacherFacade {
    @Override
    public List<TeacherDTO> getAllTeachers() {
        return Collections.emptyList();
    }

    @Override
    public Optional<TeacherDTO> getTeacherById(int id) {
        return Optional.empty();
    }

    @Override
    public TeacherDTO addTeacher(TeacherDTO teacher) {
        throw new UnsupportedOperationException("addTeacher not implemented yet");
    }

    @Override
    public void deleteTeacher(int id) {
        throw new UnsupportedOperationException("deleteTeacher not implemented yet");
    }
}
