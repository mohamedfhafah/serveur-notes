package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@SuppressWarnings({
        "PMD.UnitTestContainsTooManyAsserts",
        "PMD.AvoidDuplicateLiterals"
})
class TeacherServiceTest {

    private InMemoryDAO<Integer, IntegerFactory, TeacherDTO> dao;
    private TeacherService service;

    @BeforeEach
    void setUp() {
        dao = new InMemoryDAO<>(new IntegerFactory(-1));
        service = new TeacherService(dao);
    }

    @Test
    void getAllTeachers_shouldReturnAllValues() {
        dao.create(new TeacherDTO(null, "Alice", "Martin"));
        dao.create(new TeacherDTO(null, "Bob", "Durand"));

        assertThat(service.getAllTeachers()).hasSize(2);
    }

    @Test
    void findTeachers_shouldHandleNullFilters() {
        dao.create(new TeacherDTO(null, "Alice", "Martin"));

        assertThat(service.findTeachers(null, null)).hasSize(1);
    }

    @Test
    void findTeachers_shouldFilterByNameAndSurname() {
        dao.create(new TeacherDTO(null, "Alice", "Martin"));
        dao.create(new TeacherDTO(null, "Bob", "Durand"));

        List<TeacherDTO> result = service.findTeachers("Ali", "Mart");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Alice");
    }

    @Test
    void addTeacher_shouldPersistTeacher() {
        TeacherDTO created = service.addTeacher(new TeacherDTO(null, "Alice", "Martin"));

        assertThat(created.id()).isNotNull();
        assertThat(service.getTeacherById(created.id())).contains(created);
    }

    @Test
    void addTeacher_shouldWrapSqlException() throws SQLException {
        @SuppressWarnings("unchecked")
        DAO<Integer, TeacherDTO> mockDao = mock(DAO.class);
        when(mockDao.create(any())).thenThrow(new SQLException("boom"));
        TeacherService errorService = new TeacherService(mockDao);
        TeacherDTO input = new TeacherDTO(null, "X", "Y");

        assertThatThrownBy(() -> errorService.addTeacher(input))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("creating teacher");
    }

    @Test
    void updateTeacher_shouldReturnUpdatedTeacher() {
        int id = dao.create(new TeacherDTO(null, "Alice", "Martin"));
        TeacherDTO updated = service.updateTeacher(new TeacherDTO(id, "Alice2", "Martin2"));

        assertThat(updated.name()).isEqualTo("Alice2");
        assertThat(updated.surname()).isEqualTo("Martin2");
    }

    @Test
    void deleteTeacher_shouldDeleteWhenExisting() {
        int id = dao.create(new TeacherDTO(null, "Alice", "Martin"));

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
        int id = dao.create(new TeacherDTO(null, "Alice", "Martin"));

        service.deleteTeacher(id, 0L);

        assertThat(service.getTeacherById(id)).isEmpty();
    }

    @Test
    void deleteTeacherWithVersion_shouldFailWhenMissing() {
        assertThatThrownBy(() -> service.deleteTeacher(777, 0L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Teacher not found");
    }
}
