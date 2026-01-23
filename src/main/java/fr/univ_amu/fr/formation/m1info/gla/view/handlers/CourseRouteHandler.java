package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.view.RouteHandler;
import io.javalin.Javalin;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.NotFoundResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Handles routes related to Courses.
 * Migrated from CourseController.
 */
public class CourseRouteHandler implements RouteHandler {

    @Override
    public void registerRoutes(Javalin app, AppController controller) {

        // Search courses
        app.post("/course/find", ctx -> {
            String name = ctx.formParam("name");
            List<CourseDTO> listCourse = controller.findCoursesByName(name);
            Map<String, Object> params = new HashMap<>();
            params.put("listCourses", listCourse);
            ctx.render("listcourses.jte", params);
        });

        // Show course details (fill marks page)
        app.get("/course/show", ctx -> {
            String idParam = ctx.queryParam("id");
            if (idParam == null) {
                throw new NotFoundResponse("Course ID is missing");
            }

            int id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                throw new BadRequestResponse("ID must be a number");
            }

            CourseDTO course = controller.getCourseById(id)
                    .orElseThrow(() -> new NotFoundResponse("Course not found with id: " + id));
            List<StudentDTO> students = controller.getStudentsByCourse(id);
            Set<String> gradeNames = controller.getGradeNamesFromFormula(course);

            Map<String, Object> params = new HashMap<>();
            params.put("course", course);
            params.put("students", students);
            params.put("gradeNames", gradeNames);
            ctx.render("fillmarks.jte", params);
        });

        // Save marks for students
        app.post("/course/savemarks", ctx -> {
            Integer courseId = Integer.parseInt(ctx.formParam("courseId"));
            CourseDTO course = controller.getCourseById(courseId)
                    .orElseThrow(() -> new NotFoundResponse("Course not found with id: " + courseId));
            List<StudentDTO> students = controller.getStudentsByCourse(courseId);
            Set<String> gradeNames = controller.getGradeNamesFromFormula(course);

            for (StudentDTO student : students) {
                for (String gradeName : gradeNames) {
                    String paramName = "grade_" + student.id() + "_" + gradeName;
                    String value = ctx.formParam(paramName);
                    if (value != null && !value.isEmpty()) {
                        try {
                            double mark = Double.parseDouble(value);
                            controller.addMarkToStudent(student.id(), courseId, gradeName, mark);
                        } catch (NumberFormatException e) {
                            // Ignore invalid values
                        }
                    }
                }
            }

            ctx.redirect("/course/show?id=" + courseId);
        });
    }
}
