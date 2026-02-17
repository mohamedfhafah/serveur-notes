package fr.univ_amu.fr.formation.m1info.gla.view.apihttp;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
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

        Optional<StudentDTO> student = appController.getStudentById(id);
        if (student.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        ctx.status(HttpStatus.OK).json(student.get());
    }

    private void handleGetAll(@NotNull Context ctx, AppController appController) {
        List<StudentDTO> students = appController.getAllStudents();
        ctx.status(HttpStatus.OK).json(students);
    }

    private void handleDelete(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;

        Optional<StudentDTO> student = appController.getStudentById(id);
        if (student.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }

        appController.deleteStudent(id);
        ctx.status(HttpStatus.NO_CONTENT);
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
        ctx.status(HttpStatus.CREATED).json(createdStudent);
    }

    private void handleUpdate(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;
        if (appController.getStudentById(id).isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        StudentDTO studentBody = getStudentDTO(ctx);
        if (studentBody == null) return;

        if (!areCoursesValid(studentBody, appController)) {
            ctx.status(HttpStatus.UNPROCESSABLE_CONTENT);
            return;
        }
        StudentDTO updatedStudent = new StudentDTO(id, studentBody.name(), studentBody.surname(), studentBody.courses(), studentBody.marks());
        StudentDTO updatedResponse = appController.updateStudent(updatedStudent);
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
}
