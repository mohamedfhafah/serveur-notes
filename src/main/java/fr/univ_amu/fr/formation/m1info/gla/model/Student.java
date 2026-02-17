package fr.univ_amu.fr.formation.m1info.gla.model;

import fr.univ_amu.fr.formation.m1info.gla.model.formulas.CourseFormula;
import fr.univ_amu.fr.formation.m1info.gla.model.formulas.FormulaParser;
import fr.univ_amu.fr.formation.m1info.gla.model.formulas.SimpleFormulaFactory;
import fr.univ_amu.fr.formation.m1info.gla.technical.AntlrFormulaParser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Student class
 */
public class Student {
    private static final Logger log = Logger.getLogger(Student.class.getName());
    private int id;
    private final String name;
    private final String surname;
    private final List<Course> courses;
    private final Map<Course, Map<String, Double>> marks;

    /**
     * Constructor
     * @param id the identifier of the student (-1 if not in database)
     * @param name the name of the student
     * @param surname the surname of the student
     */
    public Student(int id, String name, String surname) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.courses = new ArrayList<>();
        this.marks = new HashMap<>();
    }

    /**
     * Constructor
     * @param id the identifier of the student (-1 if not in database)
     * @param name the name of the student
     * @param surname the surname of the student
     * @param courses the list of courses follow by the student
     */
    public Student(int id, String name, String surname, List<Course> courses, Map<Course, Map<String, Double>> marks) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.courses = new ArrayList<>(courses);
        this.marks = new HashMap<>();
        marks.forEach((k, v) -> this.marks.put(k, new HashMap<>(v)));
    }

    /**
     * Compute the grades of the student
     * @return the grade for each course
     */
    public Map<Course, Double> computeGrades() {
        Map<Course, Double> grades = new HashMap<>();

        for (Course course : courses) {
            if (marks.containsKey(course)) {
                FormulaParser parser = new AntlrFormulaParser(new SimpleFormulaFactory());
                CourseFormula formula;
                try {
                    formula = parser.parse(course.getFormula());
                } catch (Exception e) {
                    log.log(Level.WARNING, e, () -> "Error parsing formula for course " + course.getName());
                    continue;
                }

                Set<String> variableNames = formula.getVariableNames();
                Map<String, Double> values = marks.get(course);

                if (!values.isEmpty() && values.keySet().equals(variableNames)) {
                    double grade = formula.getGrade(values);
                    grades.put(course, grade);
                } else if (!values.isEmpty()) {
                    log.log(
                        Level.WARNING,
                        () -> "The grades provided do not match the course variables for course " + course.getName()
                    );
                }
            }
        }
        return grades;
    }

    /**
     * Add a course to the student
     * @param course the course to add
     */
    public void addCourse(Course course) {
        courses.add(course);
    }

    /**
     * Add a grade for a course to the student
     * @param course the course
     * @param variable the variable name
     * @param value the value of the grade
     */
    public void addMark(Course course, String variable, double value) {
        marks.putIfAbsent(course, new HashMap<>());
        marks.get(course).put(variable, value);
    }

    /**
     * Get the identifier of the student
     * @return the identifier
     */
    public int getId() {
        return id;
    }

    /**
     * Set the student identifier (if as -1)
     * @param id the identifier of the student
     */
    public void setId(int id) {
        if (this.id == -1) {
            this.id = id;
        }
        else {
            throw new IllegalIdSettingException("Student id already set");
        }
    }

    /**
     * Get the name of the student
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Get the surname of the student
     * @return the surname
     */
    public String getSurname() {
        return surname;
    }

    /**
     * Get the list of courses followed by the student
     * @return the list of courses
     */
    public List<Course> getCourses() {
        return courses;
    }

    /**
     * Get the grades of the student (immutable)
     * @return the dictionary of grades
     */
    public Map<Course, Map<String, Double>> getMarks() {
        return Map.copyOf(marks);
    }

}
