package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;

import java.util.List;
import java.util.Optional;

public interface StudentFacade {
    List<StudentDTO> getAllStudents();

    List<StudentDTO> findStudents(String name, String surname);

    Optional<StudentDTO> getStudentById(int id);

    StudentDTO addStudent(StudentDTO student);

    void deleteStudent(int id);

    GradeDTO getStudentGrades(StudentDTO student);
}
