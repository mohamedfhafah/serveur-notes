package fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcCourseDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcTeacherDAO;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CourseController {

    private final InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;
    private final InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO;

    public CourseController(
            InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO,
            InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO) {
        this.courseDAO = courseDAO;
        this.teacherDAO = teacherDAO;
    }


    public void registerRoutes(Javalin app) {
        app.get("/api/courses/{id}", this::handleGetId);
        app.get("/api/courses", this::handleGetAll);
        app.delete("/api/courses/{id}", this::handleDelete);
        app.post("/api/courses", this::handleCreate);
        app.put("/api/courses/{id}", this::handleUpdate);
    }

    private void handleGetId(@NotNull Context ctx) {
        Integer id = parseId(ctx);
        if (id == null) return;

        Optional<CourseDTO> course = courseDAO.get(id);
        if (course.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }

        ctx.status(HttpStatus.OK).json(course.get());
    }

    private void handleGetAll(@NotNull Context ctx) {
        List<CourseDTO> courses = courseDAO.getAll();
        ctx.status(HttpStatus.OK).json(courses);
    }

    private void handleDelete(@NotNull Context ctx) {
        Integer id = parseId(ctx);
        if (id == null) return;

        Optional<CourseDTO> course = courseDAO.get(id);
        if (course.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }

        courseDAO.delete(course.get());
        ctx.status(HttpStatus.NO_CONTENT);
    }


    private void handleCreate(@NotNull Context ctx) throws SQLException {
        CourseDTO course = getCourseDTO(ctx);

        if (course == null) return;

        int id = courseDAO.create(new CourseDTO(null, course.name(), course.description(), course.credits(), course.formula(), course.supervisorId()));
        CourseDTO created = new CourseDTO(id, course.name(), course.description(), course.credits(), course.formula(), course.supervisorId());
        ctx.status(HttpStatus.CREATED).json(created);
    }

    private void handleUpdate(@NotNull Context ctx) {
        Integer id = parseId(ctx);

        if (id == null) return;
        if (courseDAO.get(id).isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }

        CourseDTO course = getCourseDTO(ctx);
        if (course == null) return;

        CourseDTO updated = new CourseDTO(id, course.name(), course.description(), course.credits(), course.formula(), course.supervisorId());
        courseDAO.update(updated);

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

    private boolean isExistTeacher(CourseDTO course) {
        if (course.supervisorId() == null) return false;
        return teacherDAO.get(course.supervisorId()).isEmpty();
    }

    private boolean isValidFormula(CourseDTO course) {
        if (course.formula() == null) return true;
        return course.formula().isBlank();
    }

    @Nullable
    private CourseDTO getCourseDTO(@NotNull Context ctx) {
        CourseDTO course;
        try {
            course = ctx.bodyAsClass(CourseDTO.class);
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            return null;
        }

        if (isExistTeacher(course)) {
            ctx.status(HttpStatus.UNPROCESSABLE_CONTENT);
            return null;
        }

        if (isValidFormula(course)) {
            ctx.status(HttpStatus.UNPROCESSABLE_CONTENT);
            return null;
        }
        return course;
    }
}
