package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.view.RouteHandler;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.NotFoundResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registers teacher-related HTTP routes and delegates to {@link AppController}.
 * Endpoints:
 * - POST /teacher/find (form params: name, surname) -> listteachers.jte
 * - GET /teacher/add -> addteacher.jte
 * - POST /teacher/create
 * - GET /teacher/edit?id=... -> editteacher.jte
 * - POST /teacher/update
 * - POST /teacher/delete
 */
public class TeacherRouteHandler implements RouteHandler {
  private static final String TEACHER_FIND_PATH = "/teacher/find";
  private static final String SURNAME_PARAM = "surname";

  @Override
  public void registerRoutes(Javalin app, AppController controller) {
    app.post(TEACHER_FIND_PATH, ctx -> handleFind(ctx, controller));
    app.get(TEACHER_FIND_PATH, ctx -> handleFind(ctx, controller));
    app.get("/teacher/add", ctx -> ctx.render("addteacher.jte"));
    app.post("/teacher/create", ctx -> handleCreate(ctx, controller));
    app.get("/teacher/edit", ctx -> handleEdit(ctx, controller));
    app.post("/teacher/update", ctx -> handleUpdate(ctx, controller));
    app.post("/teacher/delete", ctx -> handleDelete(ctx, controller));
  }

  private void handleFind(Context ctx, AppController controller) {
    String name = ctx.formParam("name");
    String surname = ctx.formParam(SURNAME_PARAM);
    List<TeacherDTO> listTeacher = controller.findTeachers(name != null ? name : "", surname != null ? surname : "");
    render(ctx, "listteachers.jte", "listTeachers", listTeacher);
  }

  private void handleCreate(Context ctx, AppController controller) {
    String name = getRequiredFormParam(ctx, "name");
    String surname = getRequiredFormParam(ctx, SURNAME_PARAM);
    controller.createTeacher(name, surname);
    ctx.redirect(TEACHER_FIND_PATH);
  }

  private void handleEdit(Context ctx, AppController controller) {
    int id = getRequiredIntParam(ctx, "id"); // Query param for GET
    TeacherDTO teacher = controller.getTeacherById(id)
        .orElseThrow(() -> new NotFoundResponse("Teacher not found with id: " + id));
    render(ctx, "editteacher.jte", "teacher", teacher);
  }

  private void handleUpdate(Context ctx, AppController controller) {
    int id = getRequiredIntFormParam(ctx, "id"); // Form param for POST
    String name = getRequiredFormParam(ctx, "name");
    String surname = getRequiredFormParam(ctx, SURNAME_PARAM);
    controller.updateTeacher(id, name, surname);
    ctx.redirect(TEACHER_FIND_PATH);
  }

  private void handleDelete(Context ctx, AppController controller) {
    int id = getRequiredIntFormParam(ctx, "id");
    controller.deleteTeacher(id);
    ctx.redirect(TEACHER_FIND_PATH);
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
    String value = ctx.queryParam(paramName);
    return parseIntOrThrow(value, paramName);
  }

  private int getRequiredIntFormParam(Context ctx, String paramName) {
    String value = ctx.formParam(paramName);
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
}
