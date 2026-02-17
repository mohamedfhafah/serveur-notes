package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Facade for course-related operations used by the controller layer.
 */
public interface CourseFacade {
    /**
     * Returns all courses.
     *
     * @return list of courses, possibly empty
     */
    List<CourseDTO> getAllCourses();

    /**
     * Finds courses by name.
     *
     * @param name optional course name filter; null is treated as empty
     * @return matching courses, possibly empty
     */
    List<CourseDTO> findCoursesByName(String name);

    /**
     * Looks up a course by id.
     *
     * @param id course id
     * @return course if present
     */
    Optional<CourseDTO> getCourseById(int id);

    /**
     * Adds a course.
     *
     * @param course course to add
     * @return persisted course
     * @throws UnsupportedOperationException if the operation is not supported
     */
    CourseDTO addCourse(CourseDTO course);

    /**
     * Updates a course.
     *
     * @param course course to update
     * @return updated course
     */
    CourseDTO updateCourse(CourseDTO course);
    /**
     * Deletes a course by id.
     *
     * @param id course id
     * @throws UnsupportedOperationException if the operation is not supported
     */
    void deleteCourse(int id);

    /**
     * Deletes a course by id using an expected optimistic-lock version.
     *
     * @param id course id
     * @param expectedVersion expected version
     */
    void deleteCourse(int id, long expectedVersion);

    /**
     * Extracts grade variable names from the course formula.
     *
     * @param course course to inspect
     * @return set of grade names, possibly empty if parsing fails
     */
    Set<String> getGradeNamesFromFormula(CourseDTO course);

    /**
     * Returns students enrolled in a course.
     *
     * @param courseId course id
     * @return list of students, possibly empty
     */
    List<StudentDTO> getStudentsByCourse(int courseId);

    /**
     * Adds or updates a mark for a student in a course.
     *
     * @param studentId student id
     * @param courseId course id
     * @param examName assessment name (e.g., ET, CC)
     * @param mark mark value
     */
    void addMarkToStudent(int studentId, int courseId, String examName, double mark);
}
