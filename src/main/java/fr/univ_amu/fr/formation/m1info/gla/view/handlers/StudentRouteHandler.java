package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.view.RouteHandler;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.NotFoundResponse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registers student-related HTTP routes and delegates to {@link AppController}.
 */
public class StudentRouteHandler implements RouteHandler {
    private static final String STUDENT_FIND_PATH = "/student/find";
    private static final String SURNAME_PARAM = "surname";
    private static final String STUDENT_NOT_FOUND_PREFIX = "Student not found with id: ";
    private static final String COURSE_IDS_PARAM = "courseIds";
    private static final String VERSION_PARAM = "version";

    @Override
    public void registerRoutes(Javalin app, AppController controller) {
        app.get(STUDENT_FIND_PATH, ctx -> handleFind(ctx, controller));
        app.post(STUDENT_FIND_PATH, ctx -> handleFind(ctx, controller));
        app.get("/student/add", ctx -> handleAdd(ctx, controller));
        app.post("/student/create", ctx -> handleCreate(ctx, controller));
        app.get("/student/edit", ctx -> handleEdit(ctx, controller));
        app.post("/student/update", ctx -> handleUpdate(ctx, controller));
        app.post("/student/delete", ctx -> handleDelete(ctx, controller));
        app.get("/student/show", ctx -> handleShow(ctx, controller));
    }

    private void handleFind(Context ctx, AppController controller) {
        String name = ctx.formParam("name");
        String surname = ctx.formParam(SURNAME_PARAM);
        List<StudentDTO> listStudent = controller.findStudents(name != null ? name : "", surname != null ? surname : "");
        render(ctx, "liststudents.jte", "listStudents", listStudent);
    }

    private void handleAdd(Context ctx, AppController controller) {
        List<CourseDTO> allCourses = controller.getAllCourses();
        render(ctx, "addstudent.jte", "allCourses", allCourses);
    }

    private void handleCreate(Context ctx, AppController controller) {
        String name = getRequiredFormParam(ctx, "name");
        String surname = getRequiredFormParam(ctx, SURNAME_PARAM);
        List<Integer> courseIds = parseIntListOrThrow(ctx.formParams(COURSE_IDS_PARAM), COURSE_IDS_PARAM);
        controller.createStudent(name, surname, courseIds);
        ctx.redirect(STUDENT_FIND_PATH);
    }

    private void handleEdit(Context ctx, AppController controller) {
        int id = getRequiredIntParam(ctx, "id");
        StudentDTO student = controller.getStudentById(id)
            .orElseThrow(() -> new NotFoundResponse(STUDENT_NOT_FOUND_PREFIX + id));
        List<CourseDTO> allCourses = controller.getAllCourses();
        
        Map<String, Object> params = new HashMap<>();
        params.put("student", student);
        params.put("allCourses", allCourses);
        ctx.render("editstudent.jte", params);
    }

    private void handleUpdate(Context ctx, AppController controller) {
        int id = getRequiredIntFormParam(ctx, "id");
        String name = getRequiredFormParam(ctx, "name");
        String surname = getRequiredFormParam(ctx, SURNAME_PARAM);
        long expectedVersion = getRequiredLongFormParam(ctx, VERSION_PARAM);
        List<Integer> courseIds = parseIntListOrThrow(ctx.formParams(COURSE_IDS_PARAM), COURSE_IDS_PARAM);
        StudentDTO existing = controller.getStudentById(id)
            .orElseThrow(() -> new NotFoundResponse(STUDENT_NOT_FOUND_PREFIX + id));
        StudentDTO updated = new StudentDTO(id, name, surname, courseIds, existing.marks(), expectedVersion);
        controller.updateStudent(updated);
        ctx.redirect(STUDENT_FIND_PATH);
    }

    private void handleDelete(Context ctx, AppController controller) {
        int id = getRequiredIntFormParam(ctx, "id");
        controller.deleteStudent(id);
        ctx.redirect(STUDENT_FIND_PATH);
    }

    private void handleShow(Context ctx, AppController controller) {
        int id = getRequiredIntParam(ctx, "id");
        StudentDTO student = controller.getStudentById(id)
            .orElseThrow(() -> new NotFoundResponse(STUDENT_NOT_FOUND_PREFIX + id));
        GradeDTO grades = controller.getStudentGrades(student);

        Map<String, Object> params = new HashMap<>();
        params.put("grades", grades);
        params.put("student", student);
        ctx.render("grades.jte", params);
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

    private List<Integer> parseIntListOrThrow(List<String> values, String paramName) {
        List<Integer> parsed = new ArrayList<>();
        for (String value : values) {
            parsed.add(parseIntOrThrow(value, paramName));
        }
        return parsed;
    }
}
