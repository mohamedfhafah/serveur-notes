package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;

import java.util.List;
import java.util.Optional;

/**
 * Interface for Student business logic operations.
 * Facilitates testing with mocks.
 */
public interface IStudentService {

    /**
     * Find students by name and surname.
     * 
     * @param name    part of the student's name
     * @param surname part of the student's surname
     * @return list of matching students
     */
    List<StudentDTO> findStudent(String name, String surname);

    /**
     * Compute grades for a student.
     * 
     * @param studentDto the student DTO
     * @return computed grades
     */
    GradeDTO getStudentGradeDTO(StudentDTO studentDto);

    /**
     * Get a student by ID.
     * 
     * @param id the student ID
     * @return Optional containing the student if found
     */
    Optional<StudentDTO> getStudentById(int id);
}
