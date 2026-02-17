package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Application controller contract exposed to the web layer.
 * Keeps Javalin handlers decoupled from business services.
 */
public interface AppController {

    /**
     * Returns all students.
     *
     * @return list of students, possibly empty
     */
    List<StudentDTO> getAllStudents();

    /**
     * Finds students by name and surname.
     *
     * @param name optional name filter; null is treated as empty
     * @param surname optional surname filter; null is treated as empty
     * @return matching students, possibly empty
     */
    List<StudentDTO> findStudents(String name, String surname);

    /**
     * Looks up a student by id.
     *
     * @param id student id
     * @return student if present
     */
    Optional<StudentDTO> getStudentById(int id);

    /**
     * Adds a student.
     *
     * @param student student to add
     * @return persisted student
     * @throws UnsupportedOperationException if the operation is not supported
     */
    StudentDTO addStudent(StudentDTO student);

    /**
     * Deletes a student by id.
     *
     * @param id student id
     * @throws UnsupportedOperationException if the operation is not supported
     */
    void deleteStudent(int id);

    /**
     * Deletes a student by id using an expected optimistic-lock version.
     *
     * @param id student id
     * @param expectedVersion expected version
     */
    void deleteStudent(int id, long expectedVersion);
    /**
     * Creates a new student with the provided information.
     *
     * @param name student name
     * @param surname student surname
     * @param courseIds list of course IDs to enroll the student in
     */
    void createStudent(String name, String surname, List<Integer> courseIds);

    /**
     * Updates an existing student with full payload.
     *
     * @param student student to update
     * @return updated student
     */
    StudentDTO updateStudent(StudentDTO student);
    /**
     * Computes the grade bulletin for the student.
     *
     * @param student student to compute grades for
     * @return grade bulletin for the student
     */
    GradeDTO getStudentGrades(StudentDTO student);

    // ========== COURSES ==========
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
     * Creates a new course with the provided information.
     *
     * @param name course name
     * @param description course description
     * @param credits number of ECTS credits
     * @param formula course formula (optional)
     * @param teacherId teacher id (optional)
     */
    void createCourse(String name, String description, int credits, String formula, Integer teacherId);

    /**
     * Adds a course.
     *
     * @param course course to add
     * @return persisted course
     */
    CourseDTO addCourse(CourseDTO course);

    /**
     * Updates an existing course with full payload.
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
    // ========== TEACHERS ==========
    /**
     * Returns all teachers.
     *
     * @return list of teachers, possibly empty
     */
    List<TeacherDTO> getAllTeachers();

    /**
     * Finds teachers by name and/or surname.
     *
     * @param name teacher name (can be empty)
     * @param surname teacher surname (can be empty)
     * @return matching teachers
     */
    List<TeacherDTO> findTeachers(String name, String surname);

    /**
     * Looks up a teacher by id.
     *
     * @param id teacher id
     * @return teacher if present
     */
    Optional<TeacherDTO> getTeacherById(int id);

    /**
     * Adds a teacher.
     *
     * @param teacher teacher to add
     * @return persisted teacher
     * @throws UnsupportedOperationException if the operation is not supported
     */
    TeacherDTO addTeacher(TeacherDTO teacher);

    /**
     * Creates a new teacher with the provided information.
     *
     * @param name teacher name
     * @param surname teacher surname
     */
    void createTeacher(String name, String surname);

    /**
     * Updates an existing teacher.
     *
     * @param id teacher id
     * @param name teacher name
     * @param surname teacher surname
     */
    void updateTeacher(int id, String name, String surname);

    /**
     * Updates a teacher with an explicit payload (including version).
     *
     * @param teacher teacher payload
     * @return updated teacher
     */
    TeacherDTO updateTeacher(TeacherDTO teacher);

    /**
     * Deletes a teacher by id.
     *
     * @param id teacher id
     * @throws UnsupportedOperationException if the operation is not supported
     */
    void deleteTeacher(int id);

    /**
     * Deletes a teacher by id using an expected optimistic-lock version.
     *
     * @param id teacher id
     * @param expectedVersion expected version
     */
    void deleteTeacher(int id, long expectedVersion);
}
