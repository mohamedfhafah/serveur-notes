package fr.univ_amu.fr.formation.m1info.gla.view.apihttp;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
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
public class StudentController implements RouteHandler {
    private static final String STUDENT_BASE_PATH = "/api/students";
    private static final String ID_PATH_SUFFIX = "/{id}";
    private static final String STUDENT_ID_PATH = STUDENT_BASE_PATH + ID_PATH_SUFFIX;
    private static final String IF_MATCH_HEADER = "If-Match";
    private static final String ETAG_HEADER = "ETag";

    @Override
    public void registerRoutes(Javalin app, AppController controller) {
        app.get(STUDENT_ID_PATH, ctx -> handleGetId(ctx, controller));
        app.get(STUDENT_BASE_PATH, ctx -> handleGetAll(ctx, controller));
        app.delete(STUDENT_ID_PATH, ctx -> handleDelete(ctx, controller));
        app.post(STUDENT_BASE_PATH, ctx -> handleCreate(ctx, controller));
        app.put(STUDENT_ID_PATH, ctx -> handleUpdate(ctx, controller));
    }

    private void handleGetId(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;

        Optional<StudentDTO> studentOpt = appController.getStudentById(id);
        if (studentOpt.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        StudentDTO student = studentOpt.get();
        setEtag(ctx, student.version());
        ctx.status(HttpStatus.OK).json(student);
    }

    private void handleGetAll(@NotNull Context ctx, AppController appController) {
        List<StudentDTO> students = appController.getAllStudents();
        ctx.status(HttpStatus.OK).json(students);
    }

    private void handleDelete(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;

        Optional<StudentDTO> studentOpt = appController.getStudentById(id);
        if (studentOpt.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        Long expectedVersion = parseIfMatchVersion(ctx);
        if (expectedVersion == null) return;
        StudentDTO student = studentOpt.get();
        if (student.version() != expectedVersion) {
            ctx.status(HttpStatus.PRECONDITION_FAILED);
            return;
        }
        try {
            appController.deleteStudent(id, expectedVersion);
            ctx.status(HttpStatus.NO_CONTENT);
        } catch (OptimisticLockConflictException e) {
            ctx.status(HttpStatus.CONFLICT);
        }
    }

    private void handleCreate(@NotNull Context ctx, AppController appController) {
        StudentDTO studentBody = getStudentDTO(ctx);
        if (studentBody == null) return;
        if (!areCoursesValid(studentBody, appController)) {
            ctx.status(HttpStatus.UNPROCESSABLE_CONTENT);
            return;
        }
        StudentDTO newStudent = new StudentDTO(null, studentBody.name(), studentBody.surname(), studentBody.courses(), studentBody.marks());
        StudentDTO createdStudent = appController.addStudent(newStudent);
        setEtag(ctx, createdStudent.version());
        ctx.status(HttpStatus.CREATED).json(createdStudent);
    }

    private void handleUpdate(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;
        Optional<StudentDTO> existingOpt = appController.getStudentById(id);
        if (existingOpt.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        Long expectedVersion = parseIfMatchVersion(ctx);
        if (expectedVersion == null) return;
        StudentDTO existing = existingOpt.get();
        if (existing.version() != expectedVersion) {
            ctx.status(HttpStatus.PRECONDITION_FAILED);
            return;
        }
        StudentDTO studentBody = getStudentDTO(ctx);
        if (studentBody == null) return;

        if (!areCoursesValid(studentBody, appController)) {
            ctx.status(HttpStatus.UNPROCESSABLE_CONTENT);
            return;
        }
        StudentDTO updatedStudent = new StudentDTO(id, studentBody.name(), studentBody.surname(), studentBody.courses(), studentBody.marks(), expectedVersion);
        StudentDTO updatedResponse;
        try {
            updatedResponse = appController.updateStudent(updatedStudent);
        } catch (OptimisticLockConflictException e) {
            ctx.status(HttpStatus.CONFLICT);
            return;
        }
        setEtag(ctx, updatedResponse.version());
        ctx.status(HttpStatus.OK).json(updatedResponse);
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
    private StudentDTO getStudentDTO(@NotNull Context ctx) {
        try {
            return ctx.bodyAsClass(StudentDTO.class);
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            return null;
        }
    }

    private boolean areCoursesValid(StudentDTO student, AppController appController) {
        if (student.courses() == null || student.courses().isEmpty()) {
            return true;
        }
        return student.courses().stream()
                .allMatch(courseId -> appController.getCourseById(courseId).isPresent());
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
