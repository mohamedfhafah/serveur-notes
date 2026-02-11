package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.view.RouteHandler;
import io.javalin.Javalin;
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

  /**
   * Registers teacher routes on the provided Javalin instance.
   *
   * @param app Javalin app
   * @param controller application controller
   */
  @Override
  public void registerRoutes(Javalin app, AppController controller) {

    // Search teachers
    app.post("/teacher/find", ctx -> {
      String name = ctx.formParam("name");
      String surname = ctx.formParam("surname");
      List<TeacherDTO> listTeacher = controller.findTeachers(name, surname);
      Map<String, Object> params = new HashMap<>();
      params.put("listTeachers", listTeacher);
      ctx.render("listteachers.jte", params);
    });
    // List all teachers (GET version)
    app.get("/teacher/find", ctx -> {
      List<TeacherDTO> listTeacher = controller.findTeachers("", "");
      Map<String, Object> params = new HashMap<>();
      params.put("listTeachers", listTeacher);
      ctx.render("listteachers.jte", params);
    });

    // Show add teacher form
    app.get("/teacher/add", ctx -> {
      ctx.render("addteacher.jte");
    });

    // Create teacher
    app.post("/teacher/create", ctx -> {
      String name = ctx.formParam("name");
      String surname = ctx.formParam("surname");
      String email = ctx.formParam("email");
      String department = ctx.formParam("department");

      if (name == null || surname == null || name.isEmpty() || surname.isEmpty()) {
        throw new BadRequestResponse("Name and surname are required");
      }

      controller.createTeacher(name, surname, email, department);
      ctx.redirect("/teacher/find");
    });

    // Show edit teacher form
    app.get("/teacher/edit", ctx -> {
      String idParam = ctx.queryParam("id");
      if (idParam == null) {
        throw new NotFoundResponse("Teacher ID is missing");
      }

      int id;
      try {
        id = Integer.parseInt(idParam);
      } catch (NumberFormatException e) {
        throw new BadRequestResponse("ID must be a number");
      }

      TeacherDTO teacher = controller.getTeacherById(id)
          .orElseThrow(() -> new NotFoundResponse("Teacher not found with id: " + id));

      Map<String, Object> params = new HashMap<>();
      params.put("teacher", teacher);
      ctx.render("editteacher.jte", params);
    });

    // Update teacher
    app.post("/teacher/update", ctx -> {
      String idParam = ctx.formParam("id");
      if (idParam == null) {
        throw new BadRequestResponse("Teacher ID is missing");
      }

      int id;
      try {
        id = Integer.parseInt(idParam);
      } catch (NumberFormatException e) {
        throw new BadRequestResponse("ID must be a number");
      }

      String name = ctx.formParam("name");
      String surname = ctx.formParam("surname");
      String email = ctx.formParam("email");
      String department = ctx.formParam("department");

      if (name == null || surname == null || name.isEmpty() || surname.isEmpty()) {
        throw new BadRequestResponse("Name and surname are required");
      }

      controller.updateTeacher(id, name, surname, email, department);
      ctx.redirect("/teacher/find");
    });

    // Delete teacher
    app.post("/teacher/delete", ctx -> {
      String idParam = ctx.formParam("id");
      if (idParam == null) {
        throw new BadRequestResponse("Teacher ID is missing");
      }

      int id;
      try {
        id = Integer.parseInt(idParam);
      } catch (NumberFormatException e) {
        throw new BadRequestResponse("ID must be a number");
      }

      controller.deleteTeacher(id);
      ctx.redirect("/teacher/find");
    });
  }
}