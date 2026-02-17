package fr.univ_amu.fr.formation.m1info.gla.view.apihttp;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.view.RouteHandler;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

@SuppressWarnings("java:S1075")
public class TeacherController implements RouteHandler {
    private static final String TEACHER_BASE_PATH = "/api/teachers";
    private static final String ID_PATH_SUFFIX = "/{id}";
    private static final String TEACHER_ID_PATH = TEACHER_BASE_PATH + ID_PATH_SUFFIX;

    @Override
    public void registerRoutes(Javalin app, AppController controller) {
        app.get(TEACHER_ID_PATH, ctx -> handleGetId(ctx, controller));
        app.get(TEACHER_BASE_PATH, ctx -> handleGetAll(ctx, controller));
        app.delete(TEACHER_ID_PATH, ctx -> handleDelete(ctx, controller));
        app.post(TEACHER_BASE_PATH, ctx -> handleCreate(ctx, controller));
        app.put(TEACHER_ID_PATH, ctx -> handleUpdate(ctx, controller));
    }

    private void handleGetId(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;
        Optional<TeacherDTO> teacher = appController.getTeacherById(id);
        if (teacher.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        ctx.status(HttpStatus.OK).json(teacher.get());
    }

    private void handleGetAll(@NotNull Context ctx, AppController appController) {
        List<TeacherDTO> teachers = appController.getAllTeachers();
        ctx.status(HttpStatus.OK).json(teachers);
    }

    private void handleDelete(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;
        if (appController.getTeacherById(id).isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }

        appController.deleteTeacher(id);
        ctx.status(HttpStatus.NO_CONTENT);
    }

    private void handleCreate(@NotNull Context ctx, AppController appController) {
        TeacherDTO inputTeacher = getTeacherDTO(ctx);
        if (inputTeacher == null) return;
        TeacherDTO newTeacher = new TeacherDTO(null, inputTeacher.name(), inputTeacher.surname());
        TeacherDTO createdTeacher = appController.addTeacher(newTeacher);

        ctx.status(HttpStatus.CREATED).json(createdTeacher);
    }

    private void handleUpdate(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;
        if (appController.getTeacherById(id).isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }

        TeacherDTO inputTeacher = getTeacherDTO(ctx);
        if (inputTeacher == null) return;
        appController.updateTeacher(id, inputTeacher.name(), inputTeacher.surname());
        TeacherDTO updatedTeacher = appController.getTeacherById(id)
            .orElseThrow(() -> new IllegalStateException("Teacher update failed for id " + id));
        ctx.status(HttpStatus.OK).json(updatedTeacher);
    }

    private Integer parseId(Context ctx) {
        try {
            return Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            return null;
        }
    }

    @Nullable
    private TeacherDTO getTeacherDTO(@NotNull Context ctx) {
        try {
            return ctx.bodyAsClass(TeacherDTO.class);
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            return null;
        }
    }
}
