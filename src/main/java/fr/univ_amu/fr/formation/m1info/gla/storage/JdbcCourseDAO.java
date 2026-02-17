package fr.univ_amu.fr.formation.m1info.gla.storage;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCourseDAO implements DAO<Integer, CourseDTO> {
    private final DataSourceProvider dataSourceProvider;

    public JdbcCourseDAO(DataSourceProvider dataSourceProvider) {
        this.dataSourceProvider = dataSourceProvider;
    }


    @Override
    public Optional<CourseDTO> get(Integer key) {
        String sql = "SELECT id, name, description, credits, formula, teacher_id, version FROM Course WHERE id = ?";
        try (Connection conn = dataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToDTO(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error when getting course " + key, e);
        }
        return Optional.empty();
    }

    @Override
    public List<CourseDTO> getAll() {
        List<CourseDTO> courses = new ArrayList<>();
        String sql = "SELECT id, name, description, credits, formula, teacher_id, version FROM Course";
        try (Connection conn = dataSourceProvider.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                courses.add(mapResultSetToDTO(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error when getting all courses", e);
        }
        return courses;
    }

    @Override
    public Integer create(CourseDTO element) throws SQLException {
        String sql = "INSERT INTO Course (name, description, credits, formula, teacher_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, element.name());
            ps.setString(2, element.description());
            ps.setInt(3, element.credits());
            ps.setString(4, element.formula());
            if (element.supervisorId() != null) {
                ps.setInt(5, element.supervisorId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    @Override
    public void update(CourseDTO element) {
        String sql = "UPDATE Course SET name = ?, description = ?, credits = ?, formula = ?, teacher_id = ?, version = version + 1 " +
                "WHERE id = ? AND version = ?";
        try (Connection conn = dataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, element.name());
            ps.setString(2, element.description());
            ps.setInt(3, element.credits());
            ps.setString(4, element.formula());
            if (element.supervisorId() != null) {
                ps.setInt(5, element.supervisorId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.setInt(6, element.id());
            ps.setLong(7, element.version());
            if (ps.executeUpdate() == 0) {
                if (existsById(conn, element.id())) {
                    throw new OptimisticLockConflictException("Version conflict for Course id " + element.id());
                }
                throw new IllegalArgumentException("Update failed : didn't find course.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error when updating courses " + element.id(), e);
        }
    }

    @Override
    public void delete(CourseDTO element) {
        String sql = "DELETE FROM Course WHERE id = ? AND version = ?";
        try (Connection conn = dataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, element.id());
            ps.setLong(2, element.version());
            if (ps.executeUpdate() == 0) {
                if (existsById(conn, element.id())) {
                    throw new OptimisticLockConflictException("Version conflict for Course id " + element.id());
                }
                throw new IllegalArgumentException("Delete Error : course not found or already deleted.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible to delete cours " + element.id(), e);
        }
    }

    private CourseDTO mapResultSetToDTO(ResultSet rs) throws SQLException {
        Integer teacherId = rs.getInt("teacher_id");
        if (rs.wasNull()) {
            teacherId = null;
        }
        return new CourseDTO(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getInt("credits"),
                rs.getString("formula"),
                teacherId,
                rs.getLong("version")
        );
    }

    private boolean existsById(Connection conn, int id) throws SQLException {
        String sql = "SELECT 1 FROM Course WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
