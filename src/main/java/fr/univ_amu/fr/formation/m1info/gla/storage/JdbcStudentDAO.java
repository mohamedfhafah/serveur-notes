package fr.univ_amu.fr.formation.m1info.gla.storage;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class JdbcStudentDAO implements DAO<Integer, StudentDTO> {
    private final DataSourceProvider dataSourceProvider;

    public JdbcStudentDAO(DataSourceProvider dataSourceProvider) {
        this.dataSourceProvider = dataSourceProvider;
    }

    @Override
    public Optional<StudentDTO> get(Integer key) {
        try (Connection connection = dataSourceProvider.getConnection()) {
            StudentRow student = loadStudentRow(connection, key);
            if (student == null) {
                return Optional.empty();
            }

            List<Integer> courses = loadCourses(connection, key);
            Map<Integer, Map<String, Double>> marks = loadMarks(connection, key);
            return Optional.of(new StudentDTO(key, student.name(), student.surname(), courses, marks, student.version()));
        } catch (SQLException e) {
            throw new IllegalStateException("Error retrieving student " + key, e);
        }
    }

    @Override
    public List<StudentDTO> getAll() {
        List<StudentDTO> students = new ArrayList<>();
        String sqlStudents = "SELECT id, name, surname, version FROM student";

        try (Connection connection = dataSourceProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sqlStudents);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                String surname = resultSet.getString("surname");
                long version = resultSet.getLong("version");
                List<Integer> courses = loadCourses(connection, id);
                Map<Integer, Map<String, Double>> marks = loadMarks(connection, id);
                students.add(new StudentDTO(id, name, surname, courses, marks, version));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error retrieving students", e);
        }

        return students;
    }

    @Override
    public Integer create(StudentDTO element) throws SQLException {
        String insertStudent = "INSERT INTO student (name, surname) VALUES (?, ?)";
        String insertEnrollment = "INSERT INTO StudentCourse (student_id, course_id) VALUES (?, ?)";
        String insertMark = "INSERT INTO Marks (student_id, course_id, evaluation_type, mark_value) VALUES (?, ?, ?, ?)";

        try (Connection connection = dataSourceProvider.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int studentId;
                try (PreparedStatement statement = connection.prepareStatement(insertStudent, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, element.name());
                    statement.setString(2, element.surname());
                    statement.executeUpdate();

                    try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                        studentId = generatedKeys.next() ? generatedKeys.getInt(1) : -1;
                    }
                }

                if (studentId == -1) {
                    throw new SQLException("Failed to create student: no generated id returned");
                }

                insertEnrollments(connection, insertEnrollment, studentId, collectEnrolledCourseIds(element));
                insertMarks(connection, insertMark, studentId, element.marks());

                connection.commit();
                return studentId;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    @Override
    public void update(StudentDTO element) {
        String updateStudent = "UPDATE student SET name = ?, surname = ?, version = version + 1 WHERE id = ? AND version = ?";
        String deleteEnrollments = "DELETE FROM StudentCourse WHERE student_id = ?";
        String insertEnrollment = "INSERT INTO StudentCourse (student_id, course_id) VALUES (?, ?)";
        String deleteMarks = "DELETE FROM Marks WHERE student_id = ?";
        String insertMark = "INSERT INTO Marks (student_id, course_id, evaluation_type, mark_value) VALUES (?, ?, ?, ?)";

        try (Connection connection = dataSourceProvider.getConnection();
             PreparedStatement updateStatement = connection.prepareStatement(updateStudent);
             PreparedStatement deleteEnrollmentsStatement = connection.prepareStatement(deleteEnrollments);
             PreparedStatement deleteMarksStatement = connection.prepareStatement(deleteMarks)) {
            executeUpdateInTransaction(
                connection,
                element,
                updateStatement,
                deleteEnrollmentsStatement,
                deleteMarksStatement,
                insertEnrollment,
                insertMark
            );
        } catch (SQLException e) {
            throw new IllegalStateException("Error updating student " + element.id(), e);
        }
    }

    @Override
    public void delete(StudentDTO element) {
        String sql = "DELETE FROM student WHERE id = ? AND version = ?";
        try (Connection connection = dataSourceProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, element.id());
            statement.setLong(2, element.version());
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                if (existsById(connection, element.id())) {
                    throw new OptimisticLockConflictException("Version conflict for student id " + element.id());
                }
                throw new IllegalArgumentException("Delete error: student not found " + element.id());
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Technical error when deleting student " + element.id(), e);
        }
    }

    private StudentRow loadStudentRow(Connection connection, int studentId) throws SQLException {
        String sqlStudent = "SELECT name, surname, version FROM student WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sqlStudent)) {
            statement.setInt(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new StudentRow(result.getString("name"), result.getString("surname"), result.getLong("version"));
            }
        }
    }

    private List<Integer> loadCourses(Connection connection, int studentId) throws SQLException {
        List<Integer> courses = new ArrayList<>();
        String sqlCourses = "SELECT course_id FROM StudentCourse WHERE student_id = ? ORDER BY course_id";
        try (PreparedStatement statement = connection.prepareStatement(sqlCourses)) {
            statement.setInt(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    courses.add(result.getInt("course_id"));
                }
            }
        }
        return courses;
    }

    private Map<Integer, Map<String, Double>> loadMarks(Connection connection, int studentId) throws SQLException {
        Map<Integer, Map<String, Double>> marks = new HashMap<>();
        String sqlMarks = "SELECT course_id, evaluation_type, mark_value FROM Marks WHERE student_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sqlMarks)) {
            statement.setInt(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    int courseId = result.getInt("course_id");
                    String evaluationType = result.getString("evaluation_type");
                    double markValue = result.getDouble("mark_value");
                    marks.computeIfAbsent(courseId, ignored -> new HashMap<>()).put(evaluationType, markValue);
                }
            }
        }
        return marks;
    }

    private Set<Integer> collectEnrolledCourseIds(StudentDTO element) {
        Set<Integer> courseIds = new LinkedHashSet<>();
        if (element.courses() != null) {
            courseIds.addAll(element.courses());
        }
        if (element.marks() != null) {
            courseIds.addAll(element.marks().keySet());
        }
        return courseIds;
    }

    private void executeUpdateInTransaction(Connection connection,
                                            StudentDTO element,
                                            PreparedStatement updateStatement,
                                            PreparedStatement deleteEnrollmentsStatement,
                                            PreparedStatement deleteMarksStatement,
                                            String insertEnrollment,
                                            String insertMark) throws SQLException {
        connection.setAutoCommit(false);
        try {
            updateStatement.setString(1, element.name());
            updateStatement.setString(2, element.surname());
            updateStatement.setInt(3, element.id());
            updateStatement.setLong(4, element.version());
            int updatedRows = updateStatement.executeUpdate();
            if (updatedRows == 0) {
                if (existsById(connection, element.id())) {
                    throw new OptimisticLockConflictException("Version conflict for student id " + element.id());
                }
                throw new IllegalArgumentException("Student not found: " + element.id());
            }

            deleteEnrollmentsStatement.setInt(1, element.id());
            deleteEnrollmentsStatement.executeUpdate();

            deleteMarksStatement.setInt(1, element.id());
            deleteMarksStatement.executeUpdate();

            insertEnrollments(connection, insertEnrollment, element.id(), collectEnrolledCourseIds(element));
            insertMarks(connection, insertMark, element.id(), element.marks());
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private boolean existsById(Connection connection, int studentId) throws SQLException {
        String sql = "SELECT 1 FROM student WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private void insertEnrollments(Connection connection,
                                   String insertEnrollmentSql,
                                   int studentId,
                                   Set<Integer> enrolledCourseIds) throws SQLException {
        if (enrolledCourseIds.isEmpty()) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement(insertEnrollmentSql)) {
            for (Integer courseId : enrolledCourseIds) {
                statement.setInt(1, studentId);
                statement.setInt(2, courseId);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void insertMarks(Connection connection,
                             String insertMarkSql,
                             int studentId,
                             Map<Integer, Map<String, Double>> marks) throws SQLException {
        if (marks == null || marks.isEmpty()) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement(insertMarkSql)) {
            statement.setInt(1, studentId);
            for (Map.Entry<Integer, Map<String, Double>> courseEntry : marks.entrySet()) {
                Integer courseId = courseEntry.getKey();
                Map<String, Double> evaluations = courseEntry.getValue();
                statement.setInt(2, courseId);
                for (Map.Entry<String, Double> evalEntry : evaluations.entrySet()) {
                    statement.setString(3, evalEntry.getKey());
                    statement.setDouble(4, evalEntry.getValue());
                    statement.addBatch();
                }
            }
            statement.executeBatch();
        }
    }

    private record StudentRow(String name, String surname, long version) {
    }
}
