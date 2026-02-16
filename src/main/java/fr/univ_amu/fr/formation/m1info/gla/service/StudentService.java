package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.GradeConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.model.Course;
import fr.univ_amu.fr.formation.m1info.gla.model.Student;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;

import java.util.List;
import java.util.Optional;

public class StudentService {
    private final InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO;
    private final List<Course> courses;
    private final List<Teacher> teachers;
    private final StudentConvertor convertor;

    public StudentService(InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO,
                          List<Course> courses,
                          List<Teacher> teachers) {
        this.studentDAO = studentDAO;
        this.courses = courses;
        this.teachers = teachers;
        this.convertor = new StudentConvertor(courses);
    }

    public List<StudentDTO> findStudent(String name, String surname) {
        return studentDAO.getAll().stream()
            .filter(studentDTO -> studentDTO.name().contains(name) && studentDTO.surname().contains(surname))
            .toList();
    }

    public GradeDTO getStudentGradeDTO(StudentDTO studentDto) {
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
            return new StudentDTO(id, student.name(), student.surname(), student.courses(), student.marks());
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la création de l'étudiant", e);
        }
    }

    /**
     * Delete a student by ID
     *
     * @param id the student ID to delete
     */
    public void deleteStudent(int id) {
        StudentDTO student = studentDAO.get(id)
            .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec id: " + id));
        studentDAO.delete(student);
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
     * Add a mark to a student for a specific course and exam
     *
     * @param studentId the student ID
     * @param course    the course object
     * @param examName  the name of the exam (e.g., "ET", "CC", "TP")
     * @param mark      the grade value
     */
    public void addMarkToStudent(int studentId, Course course, String examName, double mark) {
        StudentDTO studentDto = studentDAO.get(studentId)
            .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));

        Student student = convertor.fromDTO(studentDto);
        student.addMark(course, examName, mark);
        studentDAO.update(convertor.toDTO(student));
    }

    /**
     * Add a mark to a student for a specific course (by ID) and exam
     *
     * @param studentId the student ID
     * @param courseId  the course ID
     * @param examName  the name of the exam (e.g., "ET", "CC", "TP")
     * @param mark      the grade value
     */
    public void addMarkToStudent(int studentId, int courseId, String examName, double mark) {
        Course course = courses.stream()
            .filter(c -> c.getId() == courseId)
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Cours non trouvé avec id: " + courseId));
        addMarkToStudent(studentId, course, examName, mark);
    }

    /**
     * Updates an existing student
     *
     * @param student the student DTO to update
     * @return updated student DTO
     */
    public StudentDTO updateStudent(StudentDTO student) {
        studentDAO.update(student);
        return student;
    }
}