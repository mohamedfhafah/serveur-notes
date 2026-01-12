package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;

import java.util.List;
import java.util.Optional;

// ... existing code ...
public class CourseService implements ICourseService {
    private final InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;
    private final List<Teacher> teachers;
    private final CourseConvertor convertor;

    public CourseService(InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO, List<Teacher> teachers) {
        this.courseDAO = courseDAO;
        this.teachers = teachers;
        this.convertor = new CourseConvertor(teachers);
    }

    public List<CourseDTO> findAllCourses() {
        return courseDAO.getAll();
    }

    public Optional<CourseDTO> getCourseById(int id) {
        return courseDAO.get(id);
    }

    public List<CourseDTO> findCourseByName(String name) {
        return courseDAO.getAll().stream()
                .filter(c -> c.name().contains(name))
                .toList();
    }

}