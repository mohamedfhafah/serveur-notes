package fr.univ_amu.fr.formation.m1info.gla.view.apihttp;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.OptimisticLockConflictException;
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
    private static final String IF_MATCH_HEADER = "If-Match";
    private static final String ETAG_HEADER = "ETag";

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
        TeacherDTO teacherDTO = teacher.get();
        setEtag(ctx, teacherDTO.version());
        ctx.status(HttpStatus.OK).json(teacherDTO);
    }

    private void handleGetAll(@NotNull Context ctx, AppController appController) {
        List<TeacherDTO> teachers = appController.getAllTeachers();
        ctx.status(HttpStatus.OK).json(teachers);
    }

    private void handleDelete(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;
        Optional<TeacherDTO> teacherOpt = appController.getTeacherById(id);
        if (teacherOpt.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        Long expectedVersion = parseIfMatchVersion(ctx);
        if (expectedVersion == null) return;
        TeacherDTO teacher = teacherOpt.get();
        if (teacher.version() != expectedVersion) {
            ctx.status(HttpStatus.PRECONDITION_FAILED);
            return;
        }
        try {
            appController.deleteTeacher(id, expectedVersion);
            ctx.status(HttpStatus.NO_CONTENT);
        } catch (OptimisticLockConflictException e) {
            ctx.status(HttpStatus.CONFLICT);
        }
    }

    private void handleCreate(@NotNull Context ctx, AppController appController) {
        TeacherDTO inputTeacher = getTeacherDTO(ctx);
        if (inputTeacher == null) return;
        TeacherDTO newTeacher = new TeacherDTO(null, inputTeacher.name(), inputTeacher.surname());
        TeacherDTO createdTeacher = appController.addTeacher(newTeacher);
        setEtag(ctx, createdTeacher.version());
        ctx.status(HttpStatus.CREATED).json(createdTeacher);
    }

    private void handleUpdate(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;
        Optional<TeacherDTO> existingOpt = appController.getTeacherById(id);
        if (existingOpt.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        Long expectedVersion = parseIfMatchVersion(ctx);
        if (expectedVersion == null) return;
        TeacherDTO existing = existingOpt.get();
        if (existing.version() != expectedVersion) {
            ctx.status(HttpStatus.PRECONDITION_FAILED);
            return;
        }

        TeacherDTO inputTeacher = getTeacherDTO(ctx);
        if (inputTeacher == null) return;
        TeacherDTO payload = new TeacherDTO(id, inputTeacher.name(), inputTeacher.surname(), expectedVersion);
        TeacherDTO updatedTeacher;
        try {
            updatedTeacher = appController.updateTeacher(payload);
        } catch (OptimisticLockConflictException e) {
            ctx.status(HttpStatus.CONFLICT);
            return;
        }
        setEtag(ctx, updatedTeacher.version());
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

    @Nullable
    private Long parseIfMatchVersion(@NotNull Context ctx) {
        String ifMatchValue = ctx.header(IF_MATCH_HEADER);
        if (ifMatchValue == null || ifMatchValue.isBlank()) {
            ctx.status(HttpStatus.PRECONDITION_FAILED);
            return null;
        }
        try {
            return parseVersionFromEtag(ifMatchValue);
        } catch (IllegalArgumentException e) {
            ctx.status(HttpStatus.PRECONDITION_FAILED);
            return null;
        }
    }

    private long parseVersionFromEtag(@NotNull String etag) {
        String value = etag.trim();
        if (value.startsWith("W/")) {
            value = value.substring(2).trim();
        }
        if (value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2) {
            value = value.substring(1, value.length() - 1);
        }
        if (value.startsWith("v")) {
            value = value.substring(1);
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid ETag version: " + etag, e);
        }
    }

    private void setEtag(@NotNull Context ctx, long version) {
        ctx.header(ETAG_HEADER, "\"v" + version + "\"");
    }
}
