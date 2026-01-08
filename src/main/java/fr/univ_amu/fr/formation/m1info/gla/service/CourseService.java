package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.model.Course;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;

import java.util.ArrayList;
import java.util.List;

public class CourseService {
    private InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;
    private final List<Course> courses;
    private final List<Teacher> teachers;


    public CourseService(){
        this.courses = new ArrayList<>();
        this.teachers = new ArrayList<>();
        initDatabase();
    }


    public List<CourseDTO> findCourse(String name) {
        List<Course> foundCourse = courses.stream().filter(e -> e.getName().contains(name)).toList();
        List<CourseDTO> courseDTOs = new ArrayList<>();
        CourseConvertor convertor = new CourseConvertor(teachers);
        for (Course course : foundCourse) {
            courseDTOs.add(convertor.toDTO(course));
        }
        return courseDTOs;
    }


    private void populate(){
        CourseDTO c1 = new CourseDTO(0, "Programmation 1", "Base de la programmation", 6,
                "max(ET; 0.5*ET + 0.5*CC)", 0);
        CourseDTO c2 = new CourseDTO(1, "Programmation Unix", "Introduction à POSIX", 3,
                "max(ET; 0.8*ET + 0.2*TP)", 1);
        CourseDTO c3 = new CourseDTO(2, "Anglais", "Anglais scientifique", 3,
                "max(ET; 0.1*ET + 0.9*CC)", 2);
        courseDAO.create(c1);
        courseDAO.create(c2);
        courseDAO.create(c3);
    }

    private void initDatabase(){
        this.courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        populate();
        CourseConvertor courseConvertor = new CourseConvertor(teachers);
        for (CourseDTO coursesDto : courseDAO.getAll()) {
            courses.add(courseConvertor.fromDTO(coursesDto));
        }
    }


    public InMemoryDAO<Integer, IntegerFactory, CourseDTO> getCourseDAO() {
        return courseDAO;
    }
}
