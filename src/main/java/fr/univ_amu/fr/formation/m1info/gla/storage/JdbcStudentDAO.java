package fr.univ_amu.fr.formation.m1info.gla.storage;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;

import java.sql.*;
import java.util.*;

public class JdbcStudentDAO implements DAO<Integer, StudentDTO>{
    private final DataSourceProvider dataSourceProvider;

    public JdbcStudentDAO(DataSourceProvider dataSourceProvider) {
        this.dataSourceProvider = dataSourceProvider;
    }


    @Override
    public Optional<StudentDTO> get(Integer key) {
        try(Connection connection = dataSourceProvider.getConnection()) {
            String sqlStudent = "SELECT * FROM student WHERE id = ?";
            String name = "";
            String surname = "";
            try (PreparedStatement statement = connection.prepareStatement(sqlStudent)){
                statement.setInt(1, key);
                try(ResultSet result = statement.executeQuery()){
                    if (!result.next()) return Optional.empty();
                    name = result.getString("name");
                    surname = result.getString("surname");
                }
            }
            List<Integer> courses = new ArrayList<>();
            String sqlCourse = "SELECT course_id FROM Marks WHERE student_id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sqlCourse)){
                statement.setInt(1, key);
                try(ResultSet result = statement.executeQuery()){
                    while (result.next()) {
                        courses.add(result.getInt("course_id"));
                    }
                }
            }
            Map<Integer, Map<String, Double>> marks = new HashMap<>();
            String sqlMark = "SELECT course_id, evaluation_type, mark_value FROM Marks WHERE student_id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sqlMark)){
                statement.setInt(1, key);
                try(ResultSet result = statement.executeQuery()){
                    while (result.next()) {
                        int courseId = result.getInt("course_id");
                        String evaluationType = result.getString("evaluation_type");
                        double markValue = result.getDouble("mark_value");
                        marks.putIfAbsent(courseId, new HashMap<>());
                        marks.get(courseId).put(evaluationType, markValue);
                    }
                }
            }
            return Optional.of(new StudentDTO(key, name, surname, courses, marks));

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public List<StudentDTO> getAll() {
        Map<Integer, StudentDTO> studentsBase = new HashMap<>();
        Map<Integer, List<Integer>> coursesMap = new HashMap<>();
        Map<Integer, Map<Integer, Map<String, Double>>> marksMap = new HashMap<>();
        try (Connection connection = dataSourceProvider.getConnection()) {
            String sqlStudents = "SELECT id, name, surname FROM student";
            try (PreparedStatement st = connection.prepareStatement(sqlStudents);
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    studentsBase.put(id, new StudentDTO(id, rs.getString("name"), rs.getString("surname"), List.of(), Map.of()));
                    coursesMap.put(id, new ArrayList<>());
                    marksMap.put(id, new HashMap<>());
                }
            }
            String sqlMarks = "SELECT student_id, course_id, evaluation_type, mark_value FROM Marks";
            try (PreparedStatement st = connection.prepareStatement(sqlMarks);
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    int sId = rs.getInt("student_id");
                    int cId = rs.getInt("course_id");
                    String type = rs.getString("evaluation_type");
                    double val = rs.getDouble("mark_value");

                    if (studentsBase.containsKey(sId)) {
                        if (!coursesMap.get(sId).contains(cId)) {
                            coursesMap.get(sId).add(cId);
                        }marksMap.get(sId)
                                .computeIfAbsent(cId, k -> new HashMap<>())
                                .put(type, val);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Didn't find all Student", e);
        }
        return studentsBase.keySet().stream()
                .map(id -> {
                    StudentDTO base = studentsBase.get(id);
                    return new StudentDTO(id, base.name(), base.surname(),
                            List.copyOf(coursesMap.get(id)),
                            Map.copyOf(marksMap.get(id)));
                })
                .toList();
    }
    @Override
    public Integer create(StudentDTO element) throws SQLException {
        String insertOnTableMarks = "INSERT INTO Marks (student_id, course_id, evaluation_type, mark_value) VALUES (?, ?, ?, ?)";
        String insertOnTableStudent = "INSERT INTO student (name, surname) VALUES (?, ?)";

        try(Connection connection = dataSourceProvider.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(insertOnTableStudent, Statement.RETURN_GENERATED_KEYS)){
            preparedStatement.setString(1, element.name());
            preparedStatement.setString(2, element.surname());
            preparedStatement.executeUpdate();
            int valueOfKey;
            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                valueOfKey = generatedKeys.next() ? generatedKeys.getInt(1) : -1;
            }
            if (element.marks() != null && !element.marks().isEmpty() && valueOfKey != -1) {
                try(PreparedStatement preparedStatementMarks = connection.prepareStatement(insertOnTableMarks)){
                    for (Integer courseId : element.marks().keySet()) {
                        for (String evaluationType : element.marks().get(courseId).keySet()) {
                            preparedStatementMarks.setInt(1, valueOfKey);
                            preparedStatementMarks.setInt(2, courseId);
                            preparedStatementMarks.setString(3, evaluationType);
                            preparedStatementMarks.setDouble(4, element.marks().get(courseId).get(evaluationType));
                            preparedStatementMarks.addBatch();

                        }
                    }
                    preparedStatementMarks.executeBatch();
                }

            }
            return valueOfKey;
        }
    }

    @Override
    public void update(StudentDTO element) {
        String updateStudent = "UPDATE student SET name = ?, surname = ? WHERE id = ?";
        String deleteMarks = "DELETE FROM Marks WHERE student_id = ?";
        String insertMarks = "INSERT INTO Marks (student_id, course_id, evaluation_type, mark_value) VALUES (?, ?, ?, ?)";

        try (Connection connection = dataSourceProvider.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement psUpdate = connection.prepareStatement(updateStudent);
                 PreparedStatement psDelete = connection.prepareStatement(deleteMarks);
                 PreparedStatement psInsert = connection.prepareStatement(insertMarks)) {
                psUpdate.setString(1, element.name());
                psUpdate.setString(2, element.surname());
                psUpdate.setInt(3, element.id());
                psUpdate.executeUpdate();
                psDelete.setInt(1, element.id());
                psDelete.executeUpdate();
                if (element.marks() != null && !element.marks().isEmpty()) {
                    for (var courseEntry : element.marks().entrySet()) {
                        for (var evalEntry : courseEntry.getValue().entrySet()) {
                            psInsert.setInt(1, element.id());
                            psInsert.setInt(2, courseEntry.getKey());
                            psInsert.setString(3, evalEntry.getKey());
                            psInsert.setDouble(4, evalEntry.getValue());
                            psInsert.addBatch();
                        }
                    }
                    psInsert.executeBatch();
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error Update : " + element.id(), e);
        }
    }

    @Override
    public void delete(StudentDTO element) {
        String sql = "DELETE FROM student WHERE id = ? AND name = ? AND surname = ?";
        try (Connection conn = this.dataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, element.id());
            ps.setString(2, element.name());
            ps.setString(3, element.surname());
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new RuntimeException("Delete Error");
            }
            System.out.println("Student " + element.id() + " deleting successful.");
        } catch (SQLException e) {
            throw new RuntimeException("technical error when deleting Student " + element.id(), e);
        }
    }
}
