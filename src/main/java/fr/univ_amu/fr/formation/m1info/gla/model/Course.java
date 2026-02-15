package fr.univ_amu.fr.formation.m1info.gla.model;

import java.util.Objects;

/**
 * Course class
 */
public class Course {
    private int id;
    private final String name;
    private final String description;
    private final int credits;
    private final String formula;
    private final Teacher supervisor;

    /**
     * Constructor
     * @param id the identifier of the course (-1 if not in database)
     * @param name the name of the course
     * @param description the description of the course
     * @param credits the number of credits (ECTS)
     * @param formula the formula to compute the grade
     */
    public Course(int id, String name, String description, int credits, String formula) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.credits = credits;
        this.formula = formula;
        this.supervisor = null;
    }

    /**
     * Constructor with supervisor
     * @param id the identifier of the course (-1 if not in database)
     * @param name the name of the course
     * @param description the description of the course
     * @param credits the number of credits (ECTS)
     * @param formula the formula to compute the grade
     * @param supervisor the course supervisor
     */
    public Course(int id, String name, String description, int credits, String formula, Teacher supervisor) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.credits = credits;
        this.formula = formula;
        this.supervisor = supervisor;
    }

    /**
     * Get the identifier of the course
     * @return the identifier
     */
    public int getId() {
        return id;
    }

    /**
     * Set the course identifier (if as -1)
     * @param id the identifier of the course
     */
    public void setId(int id) {
        if (this.id == -1) {
            this.id = id;
        }
        else {
            throw new IllegalIdSettingException("Course id already set");
        }
    }

    /**
     * The name of the course
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * The description of the course
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * The number of credits (ECTS) for this course
     * @return the number of credits
     */
    public int getCredits() {
        return credits;
    }

    /**
     * The formula for computing the grades
     * @return the formula
     */
    public String getFormula() {
        return formula;
    }

    /**
     * The supervisor of the course
     * @return the supervisor
     */
    public Teacher getSupervisor() {
        return supervisor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Course course = (Course) o;
        return id == course.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}