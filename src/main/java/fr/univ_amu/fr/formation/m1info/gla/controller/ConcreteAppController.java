package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacadeImpl;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacadeImpl;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacadeImpl;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import fr.univ_amu.fr.formation.m1info.gla.service.TeacherService;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Concrete application controller that delegates to facade classes.
 * Acts as a thin adapter between the web layer and business services.
 */
public class ConcreteAppController implements AppController {

    private final StudentService studentService;
    private final CourseService courseService;
    private final StudentFacade studentFacade;
    private final CourseFacade courseFacade;
    private final TeacherFacade teacherFacade;

    /**
     * Creates the controller with services and builds default facades.
     *
     * @param studentService student service
     * @param courseService  course service
     */
    public ConcreteAppController(StudentService studentService, CourseService courseService) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.studentFacade = new StudentFacadeImpl(studentService);
        this.courseFacade = new CourseFacadeImpl(courseService, studentService);
        this.teacherFacade = new TeacherFacadeImpl(new TeacherService(new InMemoryDAO<>(new IntegerFactory(-1))));
    }

    /**
     * Creates the controller with explicit facades (preferred for tests/injection).
     *
     * @param studentFacade student facade
     * @param courseFacade  course facade
     * @param teacherFacade teacher facade
     */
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
        return studentFacade.getAllStudents();
    }

    @Override
    public List<StudentDTO> findStudents(String name, String surname) {
        return studentFacade.findStudents(name, surname);
    }

    @Override
    public Optional<StudentDTO> getStudentById(int id) {
        return studentFacade.getStudentById(id);
    }

    @Override
    public StudentDTO addStudent(StudentDTO student) {
        return studentFacade.addStudent(student);
    }

    @Override
    public void deleteStudent(int id) {
        studentFacade.deleteStudent(id);
    }

    @Override
    public void createStudent(String name, String surname) {
        StudentDTO newStudent = new StudentDTO(-1, name, surname, new java.util.ArrayList<>(), new java.util.HashMap<>());
        studentFacade.addStudent(newStudent);
    }

    @Override
    public void updateStudent(int id, String name, String surname) {
        StudentDTO existing = studentFacade.getStudentById(id)
            .orElseThrow(() -> new IllegalArgumentException("Student not found: " + id));
        StudentDTO updatedStudent = new StudentDTO(id, name, surname, existing.courses(), existing.marks());
        studentFacade.updateStudent(updatedStudent);
    }

    @Override
    public GradeDTO getStudentGrades(StudentDTO student) {
        return studentFacade.getStudentGrades(student);
    }

    // ========== COURSES ==========

    @Override
    public List<CourseDTO> getAllCourses() {
        return courseFacade.getAllCourses();
    }

    @Override
    public List<CourseDTO> findCoursesByName(String name) {
        return courseFacade.findCoursesByName(name);
    }

    @Override
    public Optional<CourseDTO> getCourseById(int id) {
        return courseFacade.getCourseById(id);
    }

    @Override
    public CourseDTO addCourse(CourseDTO course) {
        return courseFacade.addCourse(course);
    }

    @Override
    public void deleteCourse(int id) {
        courseFacade.deleteCourse(id);
    }

    @Override
    public void createCourse(String name, String formula, Integer teacherId) {
        CourseDTO newCourse = new CourseDTO(-1, name, "", 0, formula != null ? formula : "", teacherId);
        courseFacade.addCourse(newCourse);
    }

    @Override
    public void updateCourse(int id, String name, String formula, Integer teacherId) {
        CourseDTO existing = courseFacade.getCourseById(id)
            .orElseThrow(() -> new IllegalArgumentException("Course not found: " + id));
        CourseDTO updatedCourse = new CourseDTO(id, name, existing.description(), existing.credits(),
            formula != null ? formula : existing.formula(), teacherId);
        courseFacade.updateCourse(updatedCourse);
    }

    @Override
    public Set<String> getGradeNamesFromFormula(CourseDTO course) {
        return courseFacade.getGradeNamesFromFormula(course);
    }

    @Override
    public List<StudentDTO> getStudentsByCourse(int courseId) {
        return courseFacade.getStudentsByCourse(courseId);
    }

    @Override
    public void addMarkToStudent(int studentId, int courseId, String examName, double mark) {
        courseFacade.addMarkToStudent(studentId, courseId, examName, mark);
    }

    // ========== TEACHERS ==========

    @Override
    public List<TeacherDTO> getAllTeachers() {
        return teacherFacade.getAllTeachers();
    }

    @Override
    public List<TeacherDTO> findTeachers(String name, String surname) {
        return teacherFacade.findTeachers(name, surname);
    }

    @Override
    public Optional<TeacherDTO> getTeacherById(int id) {
        return teacherFacade.getTeacherById(id);
    }

    @Override
    public TeacherDTO addTeacher(TeacherDTO teacher) {
        return teacherFacade.addTeacher(teacher);
    }

    @Override
    public void createTeacher(String name, String surname, String email, String department) {
        TeacherDTO newTeacher = new TeacherDTO(-1, name, surname, email, department);
        teacherFacade.addTeacher(newTeacher);
    }

    @Override
    public void updateTeacher(int id, String name, String surname, String email, String department) {
        TeacherDTO updatedTeacher = new TeacherDTO(id, name, surname, email, department);
        teacherFacade.updateTeacher(updatedTeacher);
    }

    @Override
    public void deleteTeacher(int id) {
        teacherFacade.deleteTeacher(id);
    }
}