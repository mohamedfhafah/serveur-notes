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
     * Finds teachers by name and/or surname.
     *
     * @param name teacher name (can be empty)
     * @param surname teacher surname (can be empty)
     * @return matching teachers
     */
    List<TeacherDTO> findTeachers(String name, String surname);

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
     */
    TeacherDTO addTeacher(TeacherDTO teacher);

    /**
     * Updates an existing teacher.
     *
     * @param teacher teacher to update
     * @return updated teacher
     */
    TeacherDTO updateTeacher(TeacherDTO teacher);

    /**
     * Deletes a teacher by id.
     *
     * @param id teacher id
     */
    void deleteTeacher(int id);

    /**
     * Deletes a teacher by id using an expected optimistic-lock version.
     *
     * @param id teacher id
     * @param expectedVersion expected version
     */
    void deleteTeacher(int id, long expectedVersion);
}
