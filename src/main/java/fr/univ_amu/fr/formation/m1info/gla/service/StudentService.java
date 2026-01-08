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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudentService {
    private InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO;
    private final List<Student> students;
    private final List<Course> courses;
    private final List<Teacher> teachers;

    public StudentService(){
        this.students = new ArrayList<>();
        this.courses = new ArrayList<>();
        this.teachers = new ArrayList<>();
        initDatabase();
    }

    private void populate(){
        StudentDTO s1 = new StudentDTO(0, "Bidauchon", "Raymond", List.of(0, 1),
                Map.of(0, Map.of("ET", 10.0, "CC", 15.0),
                        1, Map.of("ET", 8.0, "TP", 12.0)));
        StudentDTO s2 = new StudentDTO(0, "Unel", "Sylvie", List.of(0, 2),
                Map.of(0, Map.of("ET", 14.0, "CC", 18.0),
                        2, Map.of("ET", 2.0, "TP", 8.0)));
        studentDAO.create(s1);
        studentDAO.create(s2);
    }

    public List<StudentDTO> findStudent(String name, String surname){
        List<Student> foundStudent = students.stream().filter(e -> e.getName().contains(name)
                && e.getSurname().contains(surname)).toList();
        List<StudentDTO> studentDTOs = new ArrayList<>();
        StudentConvertor convertor = new StudentConvertor(courses);
        for (Student student : foundStudent) {
            studentDTOs.add(convertor.toDTO(student));
        }
        return studentDTOs;
    }

    public GradeDTO getStudentGradeDTO(StudentDTO studentDto) {
        StudentConvertor studentConvertor = new StudentConvertor(courses);
        GradeConvertor gradeConvertor = new GradeConvertor(teachers);
        Student student = studentConvertor.fromDTO(studentDto);
        var grade = student.computeGrades();
        return gradeConvertor.toDTO(grade);
    }

    private void initDatabase(){
        this.studentDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        populate();

        StudentConvertor studentConvertor = new StudentConvertor(courses);
        for (StudentDTO studentDto : studentDAO.getAll()) {
            students.add(studentConvertor.fromDTO(studentDto));
        }
    }

    public InMemoryDAO<Integer, IntegerFactory, StudentDTO> getStudentDAO(){
        return this.studentDAO;
    }

}

