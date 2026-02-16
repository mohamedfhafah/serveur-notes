package fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP;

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

public class StudentController implements RouteHandler {

    private final AppController appController;

    public StudentController(AppController appController) {
        this.appController = appController;
    }

    @Override
    public void registerRoutes(Javalin app, AppController controller) {
        app.get("/api/students/{id}", this::handleGetId);
        app.get("/api/students", this::handleGetAll);
        app.delete("/api/students/{id}", this::handleDelete);
        app.post("/api/students", this::handleCreate);
        app.put("/api/students/{id}", this::handleUpdate);
    }

    private void handleGetId(@NotNull Context ctx) {
        Integer id = parseId(ctx);
        if (id == null) return;

        Optional<StudentDTO> student = appController.getStudentById(id);
        if (student.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        ctx.status(HttpStatus.OK).json(student.get());
    }

    private void handleGetAll(@NotNull Context ctx) {
        List<StudentDTO> students = appController.getAllStudents();
        ctx.status(HttpStatus.OK).json(students);
    }

    private void handleDelete(@NotNull Context ctx) {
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

    private void handleCreate(@NotNull Context ctx) {
        StudentDTO studentBody = getStudentDTO(ctx);
        if (studentBody == null) return;
        if (!areCoursesValid(studentBody)) {
            ctx.status(HttpStatus.UNPROCESSABLE_CONTENT);
            return;
        }
        StudentDTO newStudent = new StudentDTO(null, studentBody.name(), studentBody.surname(), studentBody.courses(), studentBody.marks());
        StudentDTO createdStudent = appController.addStudent(newStudent);
        ctx.status(HttpStatus.CREATED).json(createdStudent);
    }

    private void handleUpdate(@NotNull Context ctx) {
        Integer id = parseId(ctx);
        if (id == null) return;
        if (appController.getStudentById(id).isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        StudentDTO studentBody = getStudentDTO(ctx);
        if (studentBody == null) return;

        if (!areCoursesValid(studentBody)) {
            ctx.status(HttpStatus.UNPROCESSABLE_CONTENT);
            return;
        }
        appController.updateStudent(id, studentBody.name(), studentBody.surname());
        StudentDTO updatedResponse = new StudentDTO(id, studentBody.name(), studentBody.surname(), studentBody.courses(), studentBody.marks());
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

    private boolean areCoursesValid(StudentDTO student) {
        if (student.courses() == null || student.courses().isEmpty()) {
            return true;
        }
        return student.courses().stream()
                .allMatch(courseId -> appController.getCourseById(courseId).isPresent());
    }
}