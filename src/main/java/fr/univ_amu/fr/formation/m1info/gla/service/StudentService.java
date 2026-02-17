package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.GradeConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.TeacherConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.model.Course;
import fr.univ_amu.fr.formation.m1info.gla.model.Student;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class StudentService {
    private final DAO<Integer, StudentDTO> studentDAO;
    private final DAO<Integer, CourseDTO> courseDAO;
    private final DAO<Integer, TeacherDTO> teacherDAO;

    public StudentService(DAO<Integer, StudentDTO> studentDAO,
                          DAO<Integer, CourseDTO> courseDAO,
                          DAO<Integer, TeacherDTO> teacherDAO) {
        this.studentDAO = studentDAO;
        this.courseDAO = courseDAO;
        this.teacherDAO = teacherDAO;
    }

    public List<StudentDTO> findStudent(String name, String surname) {
        return studentDAO.getAll().stream()
                .filter(studentDTO -> studentDTO.name().contains(name) && studentDTO.surname().contains(surname))
                .toList();
    }

    public GradeDTO getStudentGradeDTO(StudentDTO studentDto) {
        List<Teacher> teachers = loadTeachers();
        List<Course> courses = loadCourses(teachers);

        StudentConvertor studentConvertor = new StudentConvertor(courses);
        GradeConvertor gradeConvertor = new GradeConvertor(teachers);
        Student student = studentConvertor.fromDTO(studentDto);
        var grade = student.computeGrades();
        return gradeConvertor.toDTO(grade);
    }

    public Optional<StudentDTO> getStudentById(int id) {
        return studentDAO.get(id);
    }

    /**
     * Get all students
     *
     * @return list of all students
     */
    public List<StudentDTO> getAllStudents() {
        return studentDAO.getAll();
    }

    /**
     * Add a new student
     *
     * @param student the student DTO to add
     * @return the created student DTO with its generated ID
     */
    public StudentDTO addStudent(StudentDTO student) {
        try {
            int id = studentDAO.create(student);
            return studentDAO.get(id).orElseThrow();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de la création de l'étudiant", e);
        }
    }

    /**
     * Delete a student by ID
     *
     * @param id the student ID to delete
     */
    public void deleteStudent(int id) {
        StudentDTO student = studentDAO.get(id)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant non trouvé avec id: " + id));
        studentDAO.delete(student);
    }

    /**
     * Delete a student by ID using an expected version.
     *
     * @param id the student ID
     * @param expectedVersion expected optimistic-lock version
     */
    public void deleteStudent(int id, long expectedVersion) {
        StudentDTO student = studentDAO.get(id)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant non trouvé avec id: " + id));
        studentDAO.delete(student.withVersion(expectedVersion));
    }

    /**
     * Get all students enrolled in a specific course
     *
     * @param courseId the course ID
     * @return list of students enrolled in that course
     */
    public List<StudentDTO> getStudentsByCourse(int courseId) {
        return studentDAO.getAll().stream()
                .filter(s -> s.courses().contains(courseId))
                .toList();
    }

    /**
     * Add a mark to a student for a specific course (by ID) and exam.
     *
     * @param studentId the student ID
     * @param courseId  the course ID
     * @param examName  the name of the exam (e.g., "ET", "CC", "TP")
     * @param mark      the grade value
     */
    public void addMarkToStudent(int studentId, int courseId, String examName, double mark) {
        List<Teacher> teachers = loadTeachers();
        List<Course> courses = loadCourses(teachers);

        Course course = courses.stream()
                .filter(c -> c.getId() == courseId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cours non trouvé avec id: " + courseId));

        StudentDTO studentDto = studentDAO.get(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant non trouvé"));

        StudentConvertor studentConvertor = new StudentConvertor(courses);
        Student student = studentConvertor.fromDTO(studentDto);
        student.addMark(course, examName, mark);
        StudentDTO updatedDto = studentConvertor.toDTO(student).withVersion(studentDto.version());
        studentDAO.update(updatedDto);
    }

    /**
     * Updates an existing student
     *
     * @param student the student DTO to update
     * @return updated student DTO
     */
    public StudentDTO updateStudent(StudentDTO student) {
        studentDAO.update(student);
        return studentDAO.get(student.id()).orElseThrow();
    }

    private List<Teacher> loadTeachers() {
        TeacherConvertor teacherConvertor = new TeacherConvertor();
        return teacherDAO.getAll().stream()
                .map(teacherConvertor::fromDTO)
                .toList();
    }

    private List<Course> loadCourses(List<Teacher> teachers) {
        CourseConvertor courseConvertor = new CourseConvertor(teachers);
        return courseDAO.getAll().stream()
                .map(courseConvertor::fromDTO)
                .toList();
    }
}
