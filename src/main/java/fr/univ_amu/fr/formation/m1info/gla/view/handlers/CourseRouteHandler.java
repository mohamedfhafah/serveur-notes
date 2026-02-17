package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.view.RouteHandler;
import io.javalin.Javalin;
import io.javalin.http.Context;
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
    private static final String COURSE_FIND_PATH = "/course/find";
    private static final String COURSE_NOT_FOUND_PREFIX = "Course not found with id: ";
    private static final String VERSION_PARAM = "version";

    @Override
    public void registerRoutes(Javalin app, AppController controller) {
        app.get(COURSE_FIND_PATH, ctx -> handleFind(ctx, controller));
        app.post(COURSE_FIND_PATH, ctx -> handleFind(ctx, controller));
        app.get("/course/add", ctx -> handleAdd(ctx, controller));
        app.post("/course/create", ctx -> handleCreate(ctx, controller));
        app.get("/course/edit", ctx -> handleEdit(ctx, controller));
        app.post("/course/update", ctx -> handleUpdate(ctx, controller));
        app.post("/course/delete", ctx -> handleDelete(ctx, controller));
        app.get("/course/show", ctx -> handleShow(ctx, controller));
        app.post("/course/savemarks", ctx -> handleSaveMarks(ctx, controller));
    }

    private void handleFind(Context ctx, AppController controller) {
        String name = ctx.formParam("name");
        List<CourseDTO> listCourse = controller.findCoursesByName(name != null ? name : "");
        render(ctx, "listcourses.jte", "listCourses", listCourse);
    }

    private void handleAdd(Context ctx, AppController controller) {
        List<TeacherDTO> teachers = controller.getAllTeachers();
        render(ctx, "addcourse.jte", "allTeachers", teachers);
    }

    private void handleCreate(Context ctx, AppController controller) {
        String name = getRequiredFormParam(ctx, "name");
        String description = ctx.formParam("description");
        int credits = getRequiredIntFormParam(ctx, "credits");
        String formula = ctx.formParam("formula");
        Integer teacherId = getOptionalIntFormParam(ctx, "teacherId");

        controller.createCourse(name, description, credits, formula, teacherId);
        ctx.redirect(COURSE_FIND_PATH);
    }

    private void handleEdit(Context ctx, AppController controller) {
        int id = getRequiredIntParam(ctx, "id");
        CourseDTO course = controller.getCourseById(id)
            .orElseThrow(() -> new NotFoundResponse(COURSE_NOT_FOUND_PREFIX + id));
        List<TeacherDTO> teachers = controller.getAllTeachers();

        Map<String, Object> params = new HashMap<>();
        params.put("course", course);
        params.put("allTeachers", teachers);
        ctx.render("editcourse.jte", params);
    }

    private void handleUpdate(Context ctx, AppController controller) {
        int id = getRequiredIntFormParam(ctx, "id");
        String name = getRequiredFormParam(ctx, "name");
        String description = ctx.formParam("description");
        int credits = getRequiredIntFormParam(ctx, "credits");
        String formula = ctx.formParam("formula");
        Integer teacherId = getOptionalIntFormParam(ctx, "teacherId");
        long expectedVersion = getRequiredLongFormParam(ctx, VERSION_PARAM);

        CourseDTO existing = controller.getCourseById(id)
            .orElseThrow(() -> new NotFoundResponse(COURSE_NOT_FOUND_PREFIX + id));
        CourseDTO updated = new CourseDTO(
            id,
            name,
            description != null ? description : existing.description(),
            credits,
            formula != null ? formula : existing.formula(),
            teacherId,
            expectedVersion);
        controller.updateCourse(updated);
        ctx.redirect(COURSE_FIND_PATH);
    }

    private void handleDelete(Context ctx, AppController controller) {
        int id = getRequiredIntFormParam(ctx, "id");
        controller.deleteCourse(id);
        ctx.redirect(COURSE_FIND_PATH);
    }

    private void handleShow(Context ctx, AppController controller) {
        int id = getRequiredIntParam(ctx, "id");
        CourseDTO course = controller.getCourseById(id)
            .orElseThrow(() -> new NotFoundResponse(COURSE_NOT_FOUND_PREFIX + id));
        
        List<StudentDTO> students = controller.getStudentsByCourse(id);
        Set<String> gradeNames = controller.getGradeNamesFromFormula(course);

        Map<String, Object> params = new HashMap<>();
        params.put("course", course);
        params.put("students", students);
        params.put("gradeNames", gradeNames);
        ctx.render("fillmarks.jte", params);
    }

    private void handleSaveMarks(Context ctx, AppController controller) {
        int courseId = getRequiredIntFormParam(ctx, "courseId");
        CourseDTO course = controller.getCourseById(courseId)
            .orElseThrow(() -> new NotFoundResponse(COURSE_NOT_FOUND_PREFIX + courseId));
            
        List<StudentDTO> students = controller.getStudentsByCourse(courseId);
        Set<String> gradeNames = controller.getGradeNamesFromFormula(course);

        for (StudentDTO student : students) {
            for (String gradeName : gradeNames) {
                String paramName = "grade_" + student.id() + "_" + gradeName;
                String value = ctx.formParam(paramName);
                
                if (value != null && !value.isEmpty()) {
                    double mark = parseMarkOrThrow(value);
                    controller.addMarkToStudent(student.id(), courseId, gradeName, mark);
                }
            }
        }
        ctx.redirect("/course/show?id=" + courseId);
    }

    private void render(Context ctx, String template, String key, Object value) {
        Map<String, Object> params = new HashMap<>();
        params.put(key, value);
        ctx.render(template, params);
    }

    private String getRequiredFormParam(Context ctx, String paramName) {
        String value = ctx.formParam(paramName);
        if (value == null || value.trim().isEmpty()) {
            throw new BadRequestResponse("Parameter '" + paramName + "' is required");
        }
        return value;
    }

    private int getRequiredIntParam(Context ctx, String paramName) {
        return parseIntOrThrow(ctx.queryParam(paramName), paramName);
    }

    private int getRequiredIntFormParam(Context ctx, String paramName) {
        return parseIntOrThrow(ctx.formParam(paramName), paramName);
    }

    private long getRequiredLongFormParam(Context ctx, String paramName) {
        return parseLongOrThrow(ctx.formParam(paramName), paramName);
    }

    private Integer getOptionalIntFormParam(Context ctx, String paramName) {
        String value = ctx.formParam(paramName);
        if (value == null || value.isEmpty()) {
            return null;
        }
        return parseIntOrThrow(value, paramName);
    }

    private int parseIntOrThrow(String value, String paramName) {
        if (value == null) {
            throw new BadRequestResponse("Parameter '" + paramName + "' is missing");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new BadRequestResponse("Parameter '" + paramName + "' must be a number");
        }
    }

    private long parseLongOrThrow(String value, String paramName) {
        if (value == null) {
            throw new BadRequestResponse("Parameter '" + paramName + "' is missing");
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new BadRequestResponse("Parameter '" + paramName + "' must be a number");
        }
    }

    private double parseMarkOrThrow(String value) {
        try {
            double mark = Double.parseDouble(value);
            if (mark < 0 || mark > 20) {
                throw new BadRequestResponse("Mark must be between 0 and 20");
            }
            return mark;
        } catch (NumberFormatException e) {
            throw new BadRequestResponse("Mark must be a valid number");
        }
    }
}
