package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class CourseFacadeImpl implements CourseFacade {
    private final CourseService courseService;
    private final StudentService studentService;

    public CourseFacadeImpl(CourseService courseService, StudentService studentService) {
        this.courseService = courseService;
        this.studentService = studentService;
    }

    @Override
    public List<CourseDTO> getAllCourses() {
        return courseService.findAllCourses();
    }

    @Override
    public List<CourseDTO> findCoursesByName(String name) {
        return courseService.findCourseByName(name != null ? name : "");
    }

    @Override
    public Optional<CourseDTO> getCourseById(int id) {
        return courseService.getCourseById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @throws UnsupportedOperationException always, not implemented yet
     */
    @Override
    public CourseDTO addCourse(CourseDTO course) {
        throw new UnsupportedOperationException("addCourse not supported in this facade");
    }

    @Override
    public CourseDTO updateCourse(CourseDTO course) {
        return courseService.updateCourse(course);
    }

    /**
     * {@inheritDoc}
     *
     * @throws UnsupportedOperationException always, not implemented yet
     */
    @Override
    public void deleteCourse(int id) {
        throw new UnsupportedOperationException("deleteCourse not supported in this facade");
    }

    @Override
    public Set<String> getGradeNamesFromFormula(CourseDTO course) {
        return courseService.getGradeNamesFromFormula(course);
    }

    @Override
    public List<StudentDTO> getStudentsByCourse(int courseId) {
        return studentService.getStudentsByCourse(courseId);
    }

    @Override
    public void addMarkToStudent(int studentId, int courseId, String examName, double mark) {
        studentService.addMarkToStudent(studentId, courseId, examName, mark);
    }
}