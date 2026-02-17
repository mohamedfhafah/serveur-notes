package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacade;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Concrete application controller that delegates to facade classes.
 * Acts as a thin adapter between the web layer and business services.
 */
public class ConcreteAppController implements AppController {

    private final StudentFacade studentFacade;
    private final CourseFacade courseFacade;
    private final TeacherFacade teacherFacade;

    /**
     * Creates the controller with explicit facades (preferred for tests/injection).
     *
     * @param studentFacade student facade
     * @param courseFacade  course facade
     * @param teacherFacade teacher facade
     */
    public ConcreteAppController(StudentFacade studentFacade, CourseFacade courseFacade, TeacherFacade teacherFacade) {
        this.studentFacade = studentFacade;
        this.courseFacade = courseFacade;
        this.teacherFacade = teacherFacade;
    }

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
    public void deleteStudent(int id, long expectedVersion) {
        studentFacade.deleteStudent(id, expectedVersion);
    }

    @Override
    public void createStudent(String name, String surname, List<Integer> courseIds) {
        StudentDTO newStudent = new StudentDTO(-1, name, surname, courseIds, new java.util.HashMap<>());
        studentFacade.addStudent(newStudent);
    }

    @Override
    public StudentDTO updateStudent(StudentDTO student) {
        return studentFacade.updateStudent(student);
    }

    @Override
    public GradeDTO getStudentGrades(StudentDTO student) {
        return studentFacade.getStudentGrades(student);
    }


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
    public void deleteCourse(int id, long expectedVersion) {
        courseFacade.deleteCourse(id, expectedVersion);
    }

    @Override
    public void createCourse(String name, String description, int credits, String formula, Integer teacherId) {
        CourseDTO newCourse = new CourseDTO(-1, name, description != null ? description : "", credits, formula != null ? formula : "", teacherId);
        courseFacade.addCourse(newCourse);
    }

    @Override
    public CourseDTO updateCourse(CourseDTO course) {
        return courseFacade.updateCourse(course);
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
    public void createTeacher(String name, String surname) {
        TeacherDTO newTeacher = new TeacherDTO(-1, name, surname);
        teacherFacade.addTeacher(newTeacher);
    }

    @Override
    public void updateTeacher(int id, String name, String surname) {
        TeacherDTO current = teacherFacade.getTeacherById(id)
                .orElseThrow(() -> new IllegalArgumentException("Teacher not found: " + id));
        TeacherDTO updatedTeacher = new TeacherDTO(id, name, surname, current.version());
        teacherFacade.updateTeacher(updatedTeacher);
    }

    @Override
    public TeacherDTO updateTeacher(TeacherDTO teacher) {
        return teacherFacade.updateTeacher(teacher);
    }

    @Override
    public void deleteTeacher(int id) {
        teacherFacade.deleteTeacher(id);
    }

    @Override
    public void deleteTeacher(int id, long expectedVersion) {
        teacherFacade.deleteTeacher(id, expectedVersion);
    }
}
