package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;

import java.util.List;
import java.util.Optional;

/**
 * Interface for Course business logic operations.
 * Facilitates testing with mocks.
 */
public interface ICourseService {

    /**
     * Get all courses.
     * 
     * @return list of all courses
     */
    List<CourseDTO> findAllCourses();

    /**
     * Get a course by ID.
     * 
     * @param id the course ID
     * @return Optional containing the course if found
     */
    Optional<CourseDTO> getCourseById(int id);

    /**
     * Find courses by name.
     * 
     * @param name part of the course name
     * @return list of matching courses
     */
    List<CourseDTO> findCourseByName(String name);
}
