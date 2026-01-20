package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.model.Course;
import fr.univ_amu.fr.formation.m1info.gla.model.Student;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.model.formulas.CourseFormula;
import fr.univ_amu.fr.formation.m1info.gla.model.formulas.SimpleFormulaFactory;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import fr.univ_amu.fr.formation.m1info.gla.technical.AntlrFormulaParser;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class CourseService implements ICourseService {
    private final InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;
    private final List<Teacher> teachers;
    private final CourseConvertor convertor;
    private final InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO;
    private final AntlrFormulaParser formulaParser;

    public CourseService(InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO,
                         InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO,
                         List<Teacher> teachers) {
        this.courseDAO = courseDAO;
        this.studentDAO = studentDAO;
        this.teachers = teachers;
        this.convertor = new CourseConvertor(teachers);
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

    public List<StudentDTO> getStudentsByCourse(int courseId) {
        return studentDAO.getAll().stream()
                .filter(s -> s.courses().contains(courseId))
                .toList();
    }

    /**
     * Get the variable names (grade names) from the course formula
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

    public void addMarkToStudent(int studentId, int courseId, String examName, double mark) {
        StudentDTO studentDto = studentDAO.get(studentId)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));

        CourseDTO courseDto = courseDAO.get(courseId)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé"));

        List<Course> allBusinessCourses = findAllCourses().stream()
                .map(dto -> new CourseConvertor(teachers).fromDTO(dto))
                .toList();

        StudentConvertor studentConvertor = new StudentConvertor(allBusinessCourses);
        CourseConvertor courseConvertor = new CourseConvertor(teachers);
        Student student = studentConvertor.fromDTO(studentDto);
        Course course = courseConvertor.fromDTO(courseDto);

        student.addMark(course, examName, mark);

        studentDAO.update(studentConvertor.toDTO(student));
    }
}