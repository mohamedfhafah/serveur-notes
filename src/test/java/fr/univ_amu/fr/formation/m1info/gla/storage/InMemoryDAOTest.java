package fr.univ_amu.fr.formation.m1info.gla.storage;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryDAOTest {

    StudentDTO createStudentDTO() {
        Map<Integer, Map<String, Double>> marksDto = new HashMap<>();
        marksDto.put(1, new HashMap<>());
        marksDto.get(1).put("A", 10.0);
        return new StudentDTO(1, "T", "A", List.of(1), marksDto);
    }

    @Test
    void get() {
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> dao = new InMemoryDAO<>(new IntegerFactory());
        StudentDTO sdto = createStudentDTO();
        assertTrue(dao.get(1).isEmpty());
        dao.create(sdto);
        Optional<StudentDTO> dtoReq = dao.get(1);
        assertTrue(dtoReq.isPresent());
        assertEquals("T", dtoReq.get().name());
    }

    @Test
    void getAll() {
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> dao = new InMemoryDAO<>(new IntegerFactory());
        StudentDTO sdto = createStudentDTO();
        dao.create(sdto);
        List<StudentDTO> dtoList = dao.getAll();
        assertEquals(1, dtoList.size());
    }

    @Test
    void create() {
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> dao = new InMemoryDAO<>(new IntegerFactory());
        StudentDTO sdto = createStudentDTO();
        int newId = dao.create(sdto);
        assertEquals(1, newId);
        assertTrue(dao.get(newId).isPresent());
    }

    @Test
    void update() {
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> dao = new InMemoryDAO<>(new IntegerFactory());
        StudentDTO sdto = createStudentDTO();
        int newId = dao.create(sdto);
        StudentDTO newDto = new StudentDTO(newId, "A", sdto.surname(), sdto.courses(), sdto.marks());
        dao.update(newDto);
        assertTrue(dao.get(newId).isPresent());
        assertEquals("A", newDto.name());
        assertEquals("A", dao.get(newId).get().name());
        assertEquals(newDto.surname(), dao.get(newId).get().surname());
    }

    @Test
    void delete() {
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> dao = new InMemoryDAO<>(new IntegerFactory());
        StudentDTO sdto = createStudentDTO();
        int newId = dao.create(sdto);
        assertTrue(dao.get(newId).isPresent());
        StudentDTO newDto = new StudentDTO(newId, sdto.name(), sdto.surname(), sdto.courses(), sdto.marks());
        dao.delete(newDto);
        assertFalse(dao.get(newId).isPresent());
    }

    @Test
    @DisplayName("update increments version when optimistic lock matches")
    void update_shouldIncrementVersion() {
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> dao = new InMemoryDAO<>(new IntegerFactory());
        int id = dao.create(createStudentDTO());
        StudentDTO current = dao.get(id).orElseThrow();
        StudentDTO updated = new StudentDTO(id, "Updated", current.surname(), current.courses(), current.marks(), current.version());

        dao.update(updated);

        StudentDTO afterUpdate = dao.get(id).orElseThrow();
        assertEquals(current.version() + 1, afterUpdate.version());
    }

    @Test
    @DisplayName("update throws conflict when version is stale")
    void update_shouldThrowConflictWhenVersionIsStale() {
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> dao = new InMemoryDAO<>(new IntegerFactory());
        int id = dao.create(createStudentDTO());
        StudentDTO current = dao.get(id).orElseThrow();

        dao.update(new StudentDTO(id, "First", current.surname(), current.courses(), current.marks(), current.version()));
        StudentDTO stalePayload = new StudentDTO(id, "Second", current.surname(), current.courses(), current.marks(), current.version());

        assertThrows(OptimisticLockConflictException.class, () -> dao.update(stalePayload));
    }

    @Test
    @DisplayName("delete throws conflict when version is stale")
    void delete_shouldThrowConflictWhenVersionIsStale() {
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> dao = new InMemoryDAO<>(new IntegerFactory());
        int id = dao.create(createStudentDTO());
        StudentDTO current = dao.get(id).orElseThrow();

        dao.update(new StudentDTO(id, "First", current.surname(), current.courses(), current.marks(), current.version()));
        StudentDTO stalePayload = new StudentDTO(id, current.name(), current.surname(), current.courses(), current.marks(), current.version());

        assertThrows(OptimisticLockConflictException.class, () -> dao.delete(stalePayload));
    }
}
