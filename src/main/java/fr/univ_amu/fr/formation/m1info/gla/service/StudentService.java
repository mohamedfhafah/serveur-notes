package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.GradeConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.model.Course;
import fr.univ_amu.fr.formation.m1info.gla.model.Student;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;

import java.util.List;
import java.util.Optional;

public class StudentService {
    private InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO;
    private List<Course> courses;
    private List<Teacher> teachers;
    private final StudentConvertor convertor;

    public StudentService(InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO,
                          List<Course> courses,
                          List<Teacher> teachers){
        this.studentDAO = studentDAO;
        this.courses = courses;
        this.teachers = teachers;
        this.convertor = new StudentConvertor(courses);
    }


    public List<StudentDTO> findStudent(String name, String surname){
        return studentDAO.getAll().stream()
                .filter(studentDTO -> studentDTO.name().contains(name) && studentDTO.surname().contains(surname))
                .toList();
    }

    public GradeDTO getStudentGradeDTO(StudentDTO studentDto) {
        StudentConvertor studentConvertor = new StudentConvertor(courses);
        GradeConvertor gradeConvertor = new GradeConvertor(teachers);
        Student student = studentConvertor.fromDTO(studentDto);
        var grade = student.computeGrades();
        return gradeConvertor.toDTO(grade);
    }

    public Optional<StudentDTO> getStudentById(int id){
        return studentDAO.get(id);
    }


}

