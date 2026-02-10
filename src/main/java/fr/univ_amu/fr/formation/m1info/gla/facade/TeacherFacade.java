package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;

import java.util.List;
import java.util.Optional;

/**
 * Facade for teacher-related operations used by the controller layer.
 */
public interface TeacherFacade {
    /**
     * Returns all teachers.
     *
     * @return list of teachers, possibly empty
     */
    List<TeacherDTO> getAllTeachers();

    /**
     * Looks up a teacher by id.
     *
     * @param id teacher id
     * @return teacher if present
     */
    Optional<TeacherDTO> getTeacherById(int id);

    /**
     * Adds a teacher.
     *
     * @param teacher teacher to add
     * @return persisted teacher
     * @throws UnsupportedOperationException if the operation is not supported
     */
    TeacherDTO addTeacher(TeacherDTO teacher);

    /**
     * Deletes a teacher by id.
     *
     * @param id teacher id
     * @throws UnsupportedOperationException if the operation is not supported
     */
    void deleteTeacher(int id);
}
