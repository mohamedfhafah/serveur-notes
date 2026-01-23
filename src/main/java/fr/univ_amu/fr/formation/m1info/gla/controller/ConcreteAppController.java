package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacade;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Concrete implementation of AppController.
 * Delegates business logic to Services.
 */
public class ConcreteAppController implements AppController {

    private final StudentService studentService;
    private final CourseService courseService;
    private final StudentFacade studentFacade;
    private final CourseFacade courseFacade;
    private final TeacherFacade teacherFacade;

    public ConcreteAppController(StudentService studentService, CourseService courseService) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.studentFacade = null;
        this.courseFacade = null;
        this.teacherFacade = null;
    }

    public ConcreteAppController(StudentFacade studentFacade, CourseFacade courseFacade, TeacherFacade teacherFacade) {
        this.studentService = null;
        this.courseService = null;
        this.studentFacade = studentFacade;
        this.courseFacade = courseFacade;
        this.teacherFacade = teacherFacade;
    }

    // ========== STUDENTS ==========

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

    @Override
    public StudentDTO addStudent(StudentDTO student) {
        throw new UnsupportedOperationException("addStudent not implemented yet");
    }

    @Override
    public void deleteStudent(int id) {
        throw new UnsupportedOperationException("deleteStudent not implemented yet");
    }

    @Override
    public GradeDTO getStudentGrades(StudentDTO student) {
        return studentService.getStudentGradeDTO(student);
    }

    // ========== COURSES ==========

    @Override
    public List<CourseDTO> getAllCourses() {
        return courseService.findAllCourses();
    }

    @Override
    public List<CourseDTO> findCoursesByName(String name) {
        return courseService.findCourseByName(name != null ? name : "");
    }

    @Override
    public Optional<CourseDTO> getCourseById(int id) {
        return courseService.getCourseById(id);
    }

    @Override
    public CourseDTO addCourse(CourseDTO course) {
        throw new UnsupportedOperationException("addCourse not implemented yet");
    }

    @Override
    public void deleteCourse(int id) {
        throw new UnsupportedOperationException("deleteCourse not implemented yet");
    }

    @Override
    public List<StudentDTO> getStudentsByCourse(int courseId) {
        return studentService.getStudentsByCourse(courseId);
    }

    @Override
    public void addMarkToStudent(int studentId, int courseId, String examName, double mark) {
        studentService.addMarkToStudent(studentId, courseId, examName, mark);
    }

    // ========== TEACHERS ==========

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
