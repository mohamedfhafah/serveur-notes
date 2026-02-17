package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.TeacherService;

import java.util.List;
import java.util.Optional;

/**
 * Default teacher facade backed by {@link TeacherService}.
 */
public class TeacherFacadeImpl implements TeacherFacade {
    private final TeacherService teacherService;

    /**
     * Creates the facade.
     *
     * @param teacherService teacher service (can be null for placeholder use)
     */
    public TeacherFacadeImpl(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @Override
    public List<TeacherDTO> getAllTeachers() {
        if (teacherService == null) return List.of();
        return teacherService.getAllTeachers();
    }

    @Override
    public List<TeacherDTO> findTeachers(String name, String surname) {
        if (teacherService == null) return List.of();
        return teacherService.findTeachers(
            name != null ? name : "",
            surname != null ? surname : ""
        );
    }

    @Override
    public Optional<TeacherDTO> getTeacherById(int id) {
        if (teacherService == null) return Optional.empty();
        return teacherService.getTeacherById(id);
    }

    @Override
    public TeacherDTO addTeacher(TeacherDTO teacher) {
        if (teacherService == null) {
            throw new IllegalStateException("TeacherService is required for addTeacher");
        }
        return teacherService.addTeacher(teacher);
    }

    @Override
    public TeacherDTO updateTeacher(TeacherDTO teacher) {
        if (teacherService == null) {
            throw new IllegalStateException("TeacherService is required for updateTeacher");
        }
        return teacherService.updateTeacher(teacher);
    }

    @Override
    public void deleteTeacher(int id) {
        if (teacherService == null) return;
        teacherService.deleteTeacher(id);
    }

    @Override
    public void deleteTeacher(int id, long expectedVersion) {
        if (teacherService == null) {
            throw new IllegalStateException("TeacherService is required for deleteTeacher");
        }
        teacherService.deleteTeacher(id, expectedVersion);
    }
}
