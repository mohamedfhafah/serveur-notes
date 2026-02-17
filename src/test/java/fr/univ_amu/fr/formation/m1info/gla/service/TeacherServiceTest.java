package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TeacherServiceTest {

    private static final String NAME_ALICE = "Alice";
    private static final String SURNAME_MARTIN = "Martin";

    private InMemoryDAO<Integer, IntegerFactory, TeacherDTO> dao;
    private TeacherService service;

    @BeforeEach
    void setUp() {
        dao = new InMemoryDAO<>(new IntegerFactory(-1));
        service = new TeacherService(dao);
    }

    @Test
    void getAllTeachers_shouldReturnAllValues() {
        dao.create(new TeacherDTO(null, NAME_ALICE, SURNAME_MARTIN));
        dao.create(new TeacherDTO(null, "Bob", "Durand"));

        assertThat(service.getAllTeachers()).hasSize(2);
    }

    @Test
    void findTeachers_shouldHandleNullFilters() {
        dao.create(new TeacherDTO(null, NAME_ALICE, SURNAME_MARTIN));

        assertThat(service.findTeachers(null, null)).hasSize(1);
    }

    @Test
    void findTeachers_shouldFilterByNameAndSurname() {
        dao.create(new TeacherDTO(null, NAME_ALICE, SURNAME_MARTIN));
        dao.create(new TeacherDTO(null, "Bob", "Durand"));

        assertThat(service.findTeachers("Ali", "Mart")).hasSize(1);
    }

    @Test
    void addTeacher_shouldAssignIdentifier() {
        TeacherDTO created = service.addTeacher(new TeacherDTO(null, NAME_ALICE, SURNAME_MARTIN));

        assertThat(created.id()).isNotNull();
    }

    @Test
    void addTeacher_shouldPersistTeacher() {
        TeacherDTO created = service.addTeacher(new TeacherDTO(null, NAME_ALICE, SURNAME_MARTIN));

        assertThat(service.getTeacherById(created.id())).contains(created);
    }

    @Test
    void addTeacher_shouldWrapSqlException() {
        TeacherService errorService = new TeacherService(new CreateFailingTeacherDao());
        TeacherDTO input = new TeacherDTO(null, "X", "Y");

        assertThatThrownBy(() -> errorService.addTeacher(input))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("creating teacher");
    }

    @Test
    void updateTeacher_shouldUpdateName() {
        int id = dao.create(new TeacherDTO(null, NAME_ALICE, SURNAME_MARTIN));

        TeacherDTO updated = service.updateTeacher(new TeacherDTO(id, "Alice2", "Martin2"));

        assertThat(updated.name()).isEqualTo("Alice2");
    }

    @Test
    void updateTeacher_shouldUpdateSurname() {
        int id = dao.create(new TeacherDTO(null, NAME_ALICE, SURNAME_MARTIN));

        TeacherDTO updated = service.updateTeacher(new TeacherDTO(id, "Alice2", "Martin2"));

        assertThat(updated.surname()).isEqualTo("Martin2");
    }

    @Test
    void deleteTeacher_shouldDeleteWhenExisting() {
        int id = dao.create(new TeacherDTO(null, NAME_ALICE, SURNAME_MARTIN));

        service.deleteTeacher(id);

        assertThat(service.getTeacherById(id)).isEmpty();
    }

    @Test
    void deleteTeacher_shouldIgnoreWhenMissing() {
        service.deleteTeacher(999);

        assertThat(service.getAllTeachers()).isEmpty();
    }

    @Test
    void deleteTeacherWithVersion_shouldDeleteWhenVersionMatches() {
        int id = dao.create(new TeacherDTO(null, NAME_ALICE, SURNAME_MARTIN));

        service.deleteTeacher(id, 0L);

        assertThat(service.getTeacherById(id)).isEmpty();
    }

    @Test
    void deleteTeacherWithVersion_shouldFailWhenMissing() {
        assertThatThrownBy(() -> service.deleteTeacher(777, 0L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Teacher not found");
    }

    private static final class CreateFailingTeacherDao implements DAO<Integer, TeacherDTO> {
        @Override
        public Optional<TeacherDTO> get(Integer id) {
            return Optional.empty();
        }

        @Override
        public List<TeacherDTO> getAll() {
            return List.of();
        }

        @Override
        public Integer create(TeacherDTO object) throws SQLException {
            throw new SQLException("boom");
        }

        @Override
        public void update(TeacherDTO object) {
            // no-op
        }

        @Override
        public void delete(TeacherDTO object) {
            // no-op
        }
    }
}
