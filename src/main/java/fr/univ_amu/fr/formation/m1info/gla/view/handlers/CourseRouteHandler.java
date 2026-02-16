package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.view.RouteHandler;
import io.javalin.Javalin;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.NotFoundResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Registers course-related HTTP routes and delegates to {@link AppController}.
 */
public class CourseRouteHandler implements RouteHandler {

    @Override
    public void registerRoutes(Javalin app, AppController controller) {

        // List all courses (GET version)
        app.get("/course/find", ctx -> {
            List<CourseDTO> listCourse = controller.findCoursesByName("");
            Map<String, Object> params = new HashMap<>();
            params.put("listCourses", listCourse);
            ctx.render("listcourses.jte", params);
        });

        // Search courses (POST version)
        app.post("/course/find", ctx -> {
            String name = ctx.formParam("name");
            List<CourseDTO> listCourse = controller.findCoursesByName(name);
            Map<String, Object> params = new HashMap<>();
            params.put("listCourses", listCourse);
            ctx.render("listcourses.jte", params);
        });

        // Show add course form
        app.get("/course/add", ctx -> {
            List<TeacherDTO> teachers = controller.getAllTeachers();
            Map<String, Object> params = new HashMap<>();
            params.put("allTeachers", teachers);
            ctx.render("addcourse.jte", params);
        });
        // Create course
        app.post("/course/create", ctx -> {
            String name = ctx.formParam("name");
            String formula = ctx.formParam("formula");
            String teacherIdParam = ctx.formParam("teacherId");

            if (name == null || name.isEmpty()) {
                throw new BadRequestResponse("Course name is required");
            }

            Integer teacherId = null;
            if (teacherIdParam != null && !teacherIdParam.isEmpty()) {
                try {
                    teacherId = Integer.parseInt(teacherIdParam);
                } catch (NumberFormatException e) {
                    throw new BadRequestResponse("Teacher ID must be a number");
                }
            }

            controller.createCourse(name, formula, teacherId);
            ctx.redirect("/course/find");
        });

        // Show edit course form
        app.get("/course/edit", ctx -> {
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
            List<TeacherDTO> teachers = controller.getAllTeachers();

            Map<String, Object> params = new HashMap<>();
            params.put("course", course);
            params.put("allTeachers", teachers);
            ctx.render("editcourse.jte", params);
        });

        // Update course
        app.post("/course/update", ctx -> {
            String idParam = ctx.formParam("id");
            if (idParam == null) {
                throw new BadRequestResponse("Course ID is missing");
            }

            int id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                throw new BadRequestResponse("ID must be a number");
            }

            String name = ctx.formParam("name");
            String formula = ctx.formParam("formula");
            String teacherIdParam = ctx.formParam("teacherId");

            if (name == null || name.isEmpty()) {
                throw new BadRequestResponse("Course name is required");
            }

            Integer teacherId = null;
            if (teacherIdParam != null && !teacherIdParam.isEmpty()) {
                try {
                    teacherId = Integer.parseInt(teacherIdParam);
                } catch (NumberFormatException e) {
                    throw new BadRequestResponse("Teacher ID must be a number");
                }
            }

            controller.updateCourse(id, name, formula, teacherId);
            ctx.redirect("/course/find");
        });

        // Delete course
        app.post("/course/delete", ctx -> {
            String idParam = ctx.formParam("id");
            if (idParam == null) {
                throw new BadRequestResponse("Course ID is missing");
            }

            int id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                throw new BadRequestResponse("ID must be a number");
            }

            controller.deleteCourse(id);
            ctx.redirect("/course/find");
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
            String courseIdParam = ctx.formParam("courseId");
            if (courseIdParam == null) {
                throw new BadRequestResponse("Course ID is missing");
            }

            int courseId;
            try {
                courseId = Integer.parseInt(courseIdParam);
            } catch (NumberFormatException e) {
                throw new BadRequestResponse("Course ID must be a number");
            }

            CourseDTO course = controller.getCourseById(courseId)
                .orElseThrow(() -> new NotFoundResponse("Course not found with id: " + courseId));
            List<StudentDTO> students = controller.getStudentsByCourse(courseId);
            Set<String> gradeNames = controller.getGradeNamesFromFormula(course);

            for (StudentDTO student : students) {
                for (String gradeName : gradeNames) {
                    String paramName = "grade_" + student.id() + "_" + gradeName;
                    String value = ctx.formParam(paramName);
                    if (value != null && !value.isEmpty()) {
                        double mark;
                        try {
                            mark = Double.parseDouble(value);
                        } catch (NumberFormatException e) {
                            throw new BadRequestResponse("Mark must be a number");
                        }

                        if (mark < 0 || mark > 20) {
                            throw new BadRequestResponse("Mark must be between 0 and 20");
                        }

                        controller.addMarkToStudent(student.id(), courseId, gradeName, mark);
                    }
                }
            }

            ctx.redirect("/course/show?id=" + courseId);
        });
    }
}