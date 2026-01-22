package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CourseFacade {
    List<CourseDTO> getAllCourses();

    List<CourseDTO> findCoursesByName(String name);

    Optional<CourseDTO> getCourseById(int id);

    CourseDTO addCourse(CourseDTO course);

    void deleteCourse(int id);

    Set<String> getGradeNamesFromFormula(CourseDTO course);

    List<StudentDTO> getStudentsByCourse(int courseId);

    void addMarkToStudent(int studentId, int courseId, String examName, double mark);
}
