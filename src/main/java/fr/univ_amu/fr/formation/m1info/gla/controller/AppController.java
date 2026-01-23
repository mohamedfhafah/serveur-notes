package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.TeacherDTO;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Interface defining the application controller contract.
 * Decouples the view layer from the business logic layer.
 */
public interface AppController {

    // ========== STUDENTS ==========
    List<StudentDTO> getAllStudents();

    List<StudentDTO> findStudents(String name, String surname);

    Optional<StudentDTO> getStudentById(int id);

    StudentDTO addStudent(StudentDTO student);

    void deleteStudent(int id);

    GradeDTO getStudentGrades(StudentDTO student);

    // ========== COURSES ==========
    List<CourseDTO> getAllCourses();

    List<CourseDTO> findCoursesByName(String name);

    Optional<CourseDTO> getCourseById(int id);

    CourseDTO addCourse(CourseDTO course);

    void deleteCourse(int id);

    Set<String> getGradeNamesFromFormula(CourseDTO course);

    List<StudentDTO> getStudentsByCourse(int courseId);

    void addMarkToStudent(int studentId, int courseId, String examName, double mark);

    // ========== TEACHERS ==========
    List<TeacherDTO> getAllTeachers();

    Optional<TeacherDTO> getTeacherById(int id);

    TeacherDTO addTeacher(TeacherDTO teacher);

    void deleteTeacher(int id);
}
