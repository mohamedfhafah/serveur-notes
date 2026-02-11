package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;

import java.util.List;
import java.util.Optional;

/**
 * Default student facade backed by {@link StudentService}.
 * Normalizes null search parameters to empty strings.
 */
public class StudentFacadeImpl implements StudentFacade {
    private final StudentService studentService;

    /**
     * Creates the facade.
     *
     * @param studentService student service
     */
    public StudentFacadeImpl(StudentService studentService) {
        this.studentService = studentService;
    }

    @Override
    public List<StudentDTO> getAllStudents() {
        return studentService.findStudent("", "");
    }

    @Override
    public List<StudentDTO> findStudents(String name, String surname) {
        return studentService.findStudent(name != null ? name : "", surname != null ? surname : "");
    }

    @Override
    public Optional<StudentDTO> getStudentById(int id) {
        return studentService.getStudentById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @throws UnsupportedOperationException always, not implemented yet
     */
    @Override
    public StudentDTO addStudent(StudentDTO student) {
        throw new UnsupportedOperationException("addStudent not implemented yet");
    }

    @Override
    public StudentDTO updateStudent(StudentDTO student) {
        return studentService.updateStudent(student);
    }

    /**
     * {@inheritDoc}
     *
     * @throws UnsupportedOperationException always, not implemented yet
     */
    @Override
    public void deleteStudent(int id) {
        throw new UnsupportedOperationException("deleteStudent not implemented yet");
    }

    @Override
    public GradeDTO getStudentGrades(StudentDTO student) {
        return studentService.getStudentGradeDTO(student);
    }
}
