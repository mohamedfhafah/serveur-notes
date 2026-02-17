package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;

import java.util.List;
import java.util.Optional;

/**
 * Facade for student-related operations used by the controller layer.
 */
public interface StudentFacade {
    /**
     * Returns all students.
     *
     * @return list of students, possibly empty
     */
    List<StudentDTO> getAllStudents();

    /**
     * Finds students by name and surname.
     *
     * @param name optional name filter; null is treated as empty
     * @param surname optional surname filter; null is treated as empty
     * @return matching students, possibly empty
     */
    List<StudentDTO> findStudents(String name, String surname);

    /**
     * Looks up a student by id.
     *
     * @param id student id
     * @return student if present
     */
    Optional<StudentDTO> getStudentById(int id);

    /**
     * Adds a student.
     *
     * @param student student to add
     * @return persisted student
     * @throws UnsupportedOperationException if the operation is not supported
     */
    StudentDTO addStudent(StudentDTO student);
    /**
     * Updates a student.
     *
     * @param student student to update
     * @return updated student
     */
    StudentDTO updateStudent(StudentDTO student);
    /**
     * Deletes a student by id.
     *
     * @param id student id
     * @throws UnsupportedOperationException if the operation is not supported
     */
    void deleteStudent(int id);

    /**
     * Deletes a student by id using an expected optimistic-lock version.
     *
     * @param id student id
     * @param expectedVersion expected version
     */
    void deleteStudent(int id, long expectedVersion);

    /**
     * Computes the grade bulletin for the student.
     *
     * @param student student to compute grades for
     * @return grade bulletin for the student
     */
    GradeDTO getStudentGrades(StudentDTO student);
}
