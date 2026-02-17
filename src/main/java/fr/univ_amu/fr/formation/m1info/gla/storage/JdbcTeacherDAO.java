package fr.univ_amu.fr.formation.m1info.gla.storage;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcTeacherDAO implements DAO<Integer, TeacherDTO> {

    private final DataSourceProvider dataSourceProvider;

    public JdbcTeacherDAO(DataSourceProvider dataSourceProvider) {
        this.dataSourceProvider = dataSourceProvider;
    }

    @Override
    public Optional<TeacherDTO> get(Integer key) {
        String sql = "SELECT id, name, surname, version FROM Teacher WHERE id = ?";
        try (Connection conn = dataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new TeacherDTO(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("surname"),
                        rs.getLong("version")));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error when getting Teacher " + key, e);
        }
        return Optional.empty();
    }

    @Override
    public List<TeacherDTO> getAll() {
        List<TeacherDTO> teachers = new ArrayList<>();
        String sql = "SELECT id, name, surname, version FROM Teacher";
        try (Connection conn = dataSourceProvider.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                teachers.add(new TeacherDTO(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("surname"),
                    rs.getLong("version")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error when getting Teacher", e);
        }
        return teachers;
    }

    @Override
    public Integer create(TeacherDTO element) throws SQLException {
        String sql = "INSERT INTO Teacher (name, surname) VALUES (?, ?)";
        try (Connection conn = dataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, element.name());
            ps.setString(2, element.surname());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    @Override
    public void update(TeacherDTO element) {
        String sql = "UPDATE Teacher SET name = ?, surname = ?, version = version + 1 WHERE id = ? AND version = ?";
        try (Connection conn = dataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, element.name());
            ps.setString(2, element.surname());
            ps.setInt(3, element.id());
            ps.setLong(4, element.version());

            if (ps.executeUpdate() == 0) {
                if (existsById(conn, element.id())) {
                    throw new OptimisticLockConflictException("Version conflict for Teacher id " + element.id());
                }
                throw new IllegalArgumentException("Don't find Teacher with id " + element.id());
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error when update Teacher " + element.id(), e);
        }
    }

    @Override
    public void delete(TeacherDTO element) {
        String sql = "DELETE FROM Teacher WHERE id = ? AND version = ?";
        try (Connection conn = dataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, element.id());
            ps.setLong(2, element.version());

            if (ps.executeUpdate() == 0) {
                if (existsById(conn, element.id())) {
                    throw new OptimisticLockConflictException("Version conflict for Teacher id " + element.id());
                }
                throw new IllegalArgumentException("Data does not match any Teacher or Teacher not found.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Not possible to delete Teacher " + element.id(), e);
        }
    }

    private boolean existsById(Connection conn, int id) throws SQLException {
        String sql = "SELECT 1 FROM Teacher WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
