package fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcCourseDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcStudentDAO;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class StudentController {

    private final InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO;
    private final InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;

    public StudentController(
            InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO,
            InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO) {
        this.studentDAO = studentDAO;
        this.courseDAO = courseDAO;
    }


    public void registerRoutes(Javalin app) {
        app.get("/api/students/{id}", this::handleGetId);
        app.get("/api/students", this::handleGetAll);
        app.delete("/api/students/{id}", this::handleDelete);
        app.post("/api/students", this::handleCreate);
        app.put("/api/students/{id}", this::handleUpdate);
    }


    private void handleGetId(@NotNull Context ctx) {
        Integer id = parseId(ctx);
        if (id == null) return;

        Optional<StudentDTO> student = studentDAO.get(id);
        if (student.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        ctx.status(HttpStatus.OK).json(student.get());
    }


    private void handleGetAll(@NotNull Context ctx) {
        List<StudentDTO> students = studentDAO.getAll();
        ctx.status(HttpStatus.OK).json(students);
    }


    private void handleDelete(@NotNull Context ctx) {
        Integer id = parseId(ctx);
        if (id == null) return;

        Optional<StudentDTO> student = studentDAO.get(id);
        if (student.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }

        studentDAO.delete(student.get());
        ctx.status(HttpStatus.NO_CONTENT);
    }


    private void handleCreate(@NotNull Context ctx) throws SQLException {
        StudentDTO student = getStudent(ctx);
        if (student == null) return;

        if (isExistCourses(student)) {
            ctx.status(HttpStatus.UNPROCESSABLE_CONTENT);
            return;
        }

        int id = studentDAO.create(new StudentDTO(null, student.name(), student.surname(), student.courses(), student.marks()));

        StudentDTO created = new StudentDTO(id, student.name(), student.surname(), student.courses(), student.marks());

        ctx.status(HttpStatus.CREATED).json(created);
    }


    private void handleUpdate(@NotNull Context ctx) {
        Integer id = parseId(ctx);
        if (id == null) return;

        if (studentDAO.get(id).isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }

        StudentDTO student;
        try {
            student = ctx.bodyAsClass(StudentDTO.class);
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            return;
        }

        if (isExistCourses(student)) {
            ctx.status(HttpStatus.UNPROCESSABLE_CONTENT);
            return;
        }

        StudentDTO updated = new StudentDTO(id, student.name(), student.surname(), student.courses(), student.marks());

        studentDAO.update(updated);
        ctx.status(HttpStatus.OK).json(updated);
    }

    private Integer parseId(Context ctx) {
        try {
            return Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            return null;
        }
    }

    private boolean isExistCourses(StudentDTO student) {
        if (student.courses() == null) return false;

        return !student.courses()
                .stream()
                .allMatch(id -> courseDAO.get(id).isPresent());
    }

    @Nullable
    private static StudentDTO getStudent(@NotNull Context ctx) {
        StudentDTO student;
        try {
            student = ctx.bodyAsClass(StudentDTO.class);
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            return null;
        }
        return student;
    }

}
