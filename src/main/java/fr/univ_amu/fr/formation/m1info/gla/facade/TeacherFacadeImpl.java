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
     * @param teacherService teacher service
     */
    public TeacherFacadeImpl(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @Override
    public List<TeacherDTO> getAllTeachers() {
        return teacherService.getAllTeachers();
    }

    @Override
    public List<TeacherDTO> findTeachers(String name, String surname) {
        return teacherService.findTeachers(
            name != null ? name : "",
            surname != null ? surname : ""
        );
    }

    @Override
    public Optional<TeacherDTO> getTeacherById(int id) {
        return teacherService.getTeacherById(id);
    }

    @Override
    public TeacherDTO addTeacher(TeacherDTO teacher) {
        return teacherService.addTeacher(teacher);
    }

    @Override
    public void updateTeacher(TeacherDTO teacher) {
        teacherService.updateTeacher(teacher);
    }

    @Override
    public void deleteTeacher(int id) {
        teacherService.deleteTeacher(id);
    }
}