package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.*;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;
import fr.univ_amu.fr.formation.m1info.gla.model.formulas.CourseFormula;
import fr.univ_amu.fr.formation.m1info.gla.model.formulas.SimpleFormulaFactory;
import fr.univ_amu.fr.formation.m1info.gla.technical.AntlrFormulaParser;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class CourseService {
    private final DAO<Integer, CourseDTO> courseDAO;
    private final AntlrFormulaParser formulaParser;

    public CourseService(DAO<Integer, CourseDTO> courseDAO) {
        this.courseDAO = courseDAO;
        this.formulaParser = new AntlrFormulaParser(new SimpleFormulaFactory());
    }

    public List<CourseDTO> findAllCourses() {
        return courseDAO.getAll();
    }

    public Optional<CourseDTO> getCourseById(int id) {
        return courseDAO.get(id);
    }

    public List<CourseDTO> findCourseByName(String name) {
        return courseDAO.getAll().stream()
                .filter(c -> c.name().contains(name))
                .toList();
    }

    /**
     * Get the variable names (grade names) from the course formula
     * 
     * @param courseDTO the course
     * @return set of variable names (e.g., "ET", "CC", "TP")
     */
    public Set<String> getGradeNamesFromFormula(CourseDTO courseDTO) {
        try {
            CourseFormula formula = formulaParser.parse(courseDTO.formula());
            return formula.getVariableNames();
        } catch (Exception e) {
            return Set.of();
        }
    }
    /**
     * Updates an existing course
     *
     * @param course the course DTO to update
     * @return updated course DTO
     */
    public CourseDTO updateCourse(CourseDTO course) {
        courseDAO.update(course);
        return courseDAO.get(course.id()).orElseThrow(() -> new IllegalStateException("Course not found after update"));
    }

    /**
     * Adds a new course
     *
     * @param course the course DTO to add
     * @return created course DTO with assigned ID
     */
    public CourseDTO addCourse(CourseDTO course) {
        try {
            Integer newId = courseDAO.create(course);
            return courseDAO.get(newId).orElseThrow(() -> new IllegalStateException("Failed to create course"));
        } catch (SQLException e) {
            throw new IllegalStateException("Error when creating course", e);
        }
    }

    /**
     * Deletes a course by id
     *
     * @param id the course id to delete
     */
    public void deleteCourse(int id) {
        CourseDTO course = courseDAO.get(id)
            .orElseThrow(() -> new IllegalArgumentException("Course not found: " + id));
        courseDAO.delete(course);
    }

    /**
     * Deletes a course by id using an expected version.
     *
     * @param id the course id
     * @param expectedVersion expected optimistic-lock version
     */
    public void deleteCourse(int id, long expectedVersion) {
        CourseDTO course = courseDAO.get(id)
            .orElseThrow(() -> new IllegalArgumentException("Course not found: " + id));
        courseDAO.delete(course.withVersion(expectedVersion));
    }
}
