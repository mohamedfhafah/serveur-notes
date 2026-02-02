package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Placeholder teacher facade with no backing storage.
 */
public class TeacherFacadeImpl implements TeacherFacade {
    @Override
    public List<TeacherDTO> getAllTeachers() {
        return Collections.emptyList();
    }

    @Override
    public Optional<TeacherDTO> getTeacherById(int id) {
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     *
     * @throws UnsupportedOperationException always, not implemented yet
     */
    @Override
    public TeacherDTO addTeacher(TeacherDTO teacher) {
        throw new UnsupportedOperationException("addTeacher not implemented yet");
    }

    /**
     * {@inheritDoc}
     *
     * @throws UnsupportedOperationException always, not implemented yet
     */
    @Override
    public void deleteTeacher(int id) {
        throw new UnsupportedOperationException("deleteTeacher not implemented yet");
    }
}
