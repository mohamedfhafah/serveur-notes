package fr.univ_amu.fr.formation.m1info.gla.view.apihttp;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

class InMemoryAppControllerApiSupport implements AppController {
    private static final Pattern TOKEN_PATTERN = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    private final InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO;
    private final InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;
    private final InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO;

    InMemoryAppControllerApiSupport(
            InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO,
            InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO,
            InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO) {
        this.teacherDAO = teacherDAO;
        this.courseDAO = courseDAO;
        this.studentDAO = studentDAO;
    }

    @Override
    public List<StudentDTO> getAllStudents() {
        return studentDAO.getAll();
    }

    @Override
    public List<StudentDTO> findStudents(String name, String surname) {
        String safeName = name == null ? "" : name;
        String safeSurname = surname == null ? "" : surname;
        return studentDAO.getAll().stream()
                .filter(s -> s.name().contains(safeName) && s.surname().contains(safeSurname))
                .toList();
    }

    @Override
    public Optional<StudentDTO> getStudentById(int id) {
        return studentDAO.get(id);
    }

    @Override
    public StudentDTO addStudent(StudentDTO student) {
        int id = studentDAO.create(student);
        return studentDAO.get(id).orElseThrow();
    }

    @Override
    public void deleteStudent(int id) {
        studentDAO.get(id).ifPresent(studentDAO::delete);
    }

    @Override
    public void deleteStudent(int id, long expectedVersion) {
        studentDAO.get(id).ifPresent(student -> studentDAO.delete(student.withVersion(expectedVersion)));
    }

    @Override
    public void createStudent(String name, String surname, List<Integer> courseIds) {
        addStudent(new StudentDTO(null, name, surname, courseIds, Map.of()));
    }

    @Override
    public StudentDTO updateStudent(StudentDTO student) {
        studentDAO.update(student);
        return studentDAO.get(student.id()).orElseThrow();
    }

    @Override
    public GradeDTO getStudentGrades(StudentDTO student) {
        return new GradeDTO(Map.of());
    }

    @Override
    public List<CourseDTO> getAllCourses() {
        return courseDAO.getAll();
    }

    @Override
    public List<CourseDTO> findCoursesByName(String name) {
        String safeName = name == null ? "" : name;
        return courseDAO.getAll().stream()
                .filter(c -> c.name().contains(safeName))
                .toList();
    }

    @Override
    public Optional<CourseDTO> getCourseById(int id) {
        return courseDAO.get(id);
    }

    @Override
    public void createCourse(String name, String description, int credits, String formula, Integer teacherId) {
        addCourse(new CourseDTO(null, name, description != null ? description : "", credits, formula, teacherId));
    }

    @Override
    public CourseDTO updateCourse(CourseDTO course) {
        courseDAO.update(course);
        return courseDAO.get(course.id()).orElseThrow();
    }

    @Override
    public CourseDTO addCourse(CourseDTO course) {
        int id = courseDAO.create(course);
        return courseDAO.get(id).orElseThrow();
    }

    @Override
    public void deleteCourse(int id) {
        courseDAO.get(id).ifPresent(courseDAO::delete);
    }

    @Override
    public void deleteCourse(int id, long expectedVersion) {
        courseDAO.get(id).ifPresent(course -> courseDAO.delete(course.withVersion(expectedVersion)));
    }

    @Override
    public Set<String> getGradeNamesFromFormula(CourseDTO course) {
        if (course == null || course.formula() == null || course.formula().isBlank()) {
            return Set.of();
        }
        var matcher = TOKEN_PATTERN.matcher(course.formula());
        var result = new java.util.HashSet<String>();
        while (matcher.find()) {
            String token = matcher.group();
            if (!"max".equalsIgnoreCase(token)) {
                result.add(token);
            }
        }
        return result;
    }

    @Override
    public List<StudentDTO> getStudentsByCourse(int courseId) {
        return studentDAO.getAll().stream()
                .filter(s -> s.courses().contains(courseId))
                .toList();
    }

    @Override
    public void addMarkToStudent(int studentId, int courseId, String examName, double mark) {
        StudentDTO student = studentDAO.get(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));
        Map<Integer, Map<String, Double>> marks = new HashMap<>(student.marks());
        marks.computeIfAbsent(courseId, ignored -> new HashMap<>()).put(examName, mark);
        studentDAO.update(new StudentDTO(student.id(), student.name(), student.surname(), student.courses(), marks, student.version()));
    }

    @Override
    public List<TeacherDTO> getAllTeachers() {
        return teacherDAO.getAll();
    }

    @Override
    public List<TeacherDTO> findTeachers(String name, String surname) {
        String safeName = name == null ? "" : name;
        String safeSurname = surname == null ? "" : surname;
        return teacherDAO.getAll().stream()
                .filter(t -> t.name().contains(safeName) && t.surname().contains(safeSurname))
                .toList();
    }

    @Override
    public Optional<TeacherDTO> getTeacherById(int id) {
        return teacherDAO.get(id);
    }

    @Override
    public TeacherDTO addTeacher(TeacherDTO teacher) {
        int id = teacherDAO.create(teacher);
        return teacherDAO.get(id).orElseThrow();
    }

    @Override
    public void createTeacher(String name, String surname) {
        addTeacher(new TeacherDTO(null, name, surname));
    }

    @Override
    public void updateTeacher(int id, String name, String surname) {
        TeacherDTO current = teacherDAO.get(id).orElseThrow(() -> new IllegalArgumentException("Teacher not found: " + id));
        teacherDAO.update(new TeacherDTO(id, name, surname, current.version()));
    }

    @Override
    public TeacherDTO updateTeacher(TeacherDTO teacher) {
        teacherDAO.update(teacher);
        return teacherDAO.get(teacher.id()).orElseThrow();
    }

    @Override
    public void deleteTeacher(int id) {
        teacherDAO.get(id).ifPresent(teacherDAO::delete);
    }

    @Override
    public void deleteTeacher(int id, long expectedVersion) {
        teacherDAO.get(id).ifPresent(teacher -> teacherDAO.delete(teacher.withVersion(expectedVersion)));
    }
}
