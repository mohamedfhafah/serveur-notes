package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import io.javalin.Javalin;
import io.javalin.http.NotFoundResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * CourseController must contain all routes for managing Course
 */
public class CourseController {
    private final Javalin app;
    private final CourseService courseService;

    public CourseController(Javalin app, CourseService courseService) {
        this.courseService = courseService;
        this.app = app;
        routes();
    }

    private void routes() {
        // Search for courses
        this.app.post("/course/find", ctx -> {
            List<CourseDTO> listCourse = courseService.findCourseByName(ctx.formParam("name"));
            Map<String, Object> params = new HashMap<>();
            params.put("listCourses", listCourse);
            ctx.render("listcourses.jte", params);
        });

        // Show course with grade entry form
        this.app.get("/course/show", ctx -> {
            Integer id = Integer.parseInt(ctx.queryParam("id"));
            CourseDTO course = courseService.getCourseById(id)
                    .orElseThrow(() -> new NotFoundResponse("Course not found with id: " + id));

            // Get students enrolled in this course
            List<StudentDTO> students = courseService.getStudentsByCourse(id);

            // Get grade names from the course formula (ET, CC, TP, etc.)
            Set<String> gradeNames = courseService.getGradeNamesFromFormula(course);

            Map<String, Object> params = new HashMap<>();
            params.put("course", course);
            params.put("students", students);
            params.put("gradeNames", gradeNames);
            ctx.render("fillmarks.jte", params);
        });

        // Save marks for students
        this.app.post("/course/savemarks", ctx -> {
            Integer courseId = Integer.parseInt(ctx.formParam("courseId"));
            CourseDTO course = courseService.getCourseById(courseId)
                    .orElseThrow(() -> new NotFoundResponse("Course not found with id: " + courseId));

            // Get students enrolled in this course
            List<StudentDTO> students = courseService.getStudentsByCourse(courseId);
            Set<String> gradeNames = courseService.getGradeNamesFromFormula(course);

            // Process form data and save marks for each student
            for (StudentDTO student : students) {
                for (String gradeName : gradeNames) {
                    String paramName = "grade_" + student.id() + "_" + gradeName;
                    String value = ctx.formParam(paramName);
                    if (value != null && !value.isEmpty()) {
                        try {
                            double mark = Double.parseDouble(value);
                            courseService.addMarkToStudent(student.id(), courseId, gradeName, mark);
                        } catch (NumberFormatException e) {
                            // Skip invalid values
                        }
                    }
                }
            }

            // Redirect back to the course page
            ctx.redirect("/course/show?id=" + courseId);
        });
    }
}