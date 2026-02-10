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
        String sql = "SELECT id, name, description, credits, formula, teacher_id FROM Course WHERE id = ?";
        try (Connection conn = dataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToDTO(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error when getting course " + key, e);
        }
        return Optional.empty();
    }

    @Override
    public List<CourseDTO> getAll() {
        List<CourseDTO> courses = new ArrayList<>();
        String sql = "SELECT id, name, description, credits, formula, teacher_id FROM Course";
        try (Connection conn = dataSourceProvider.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                courses.add(mapResultSetToDTO(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error when getting all courses", e);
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
        String sql = "UPDATE Course SET name = ?, description = ?, credits = ?, formula = ?, teacher_id = ? " +
                "WHERE id = ? AND name = ?";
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
            ps.setString(7, element.name());
            if (ps.executeUpdate() == 0) {
                throw new RuntimeException("Mise à jour échouée : cours introuvable ou déjà modifié.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'update du cours " + element.id(), e);
        }
    }

    @Override
    public void delete(CourseDTO element) {
        String sql = "DELETE FROM Course WHERE id = ? AND name = ?";
        try (Connection conn = dataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, element.id());
            ps.setString(2, element.name());
            if (ps.executeUpdate() == 0) {
                throw new RuntimeException("Delete Error : course not found or already deleted.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Impossible to delete cours " + element.id(), e);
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
                teacherId
        );
    }
}