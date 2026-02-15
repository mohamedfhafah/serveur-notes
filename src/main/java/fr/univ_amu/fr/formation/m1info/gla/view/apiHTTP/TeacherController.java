package fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcTeacherDAO;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.jetbrains.annotations.NotNull;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TeacherController {

    private final InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO;

    public TeacherController(InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO) {
        this.teacherDAO = teacherDAO;
    }

    public void registerRoutes(Javalin app) {
        app.get("/api/teachers/{id}", this::handleGetId);
        app.get("/api/teachers", this::handleGetAll);
        app.delete("/api/teachers/{id}", this::handleDelete);
        app.post("/api/teachers", this::handleCreate);
        app.put("/api/teachers/{id}", this::handleUpdate);
    }

    private Integer parseId(Context ctx){
        try {
            return Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            return null;
        }
    }

    private void handleGetId(@NotNull Context ctx) {
        Integer id = parseId(ctx);
        if(id == null) return;

        Optional<TeacherDTO> teacher = teacherDAO.get(id);
        if (teacher.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }

        ctx.status(HttpStatus.OK);
        ctx.json(teacher.get());
    }

    private void handleGetAll(@NotNull Context ctx) {
        List<TeacherDTO> teachers = teacherDAO.getAll();
        ctx.status(HttpStatus.OK);
        ctx.json(teachers);
    }

    private void handleDelete(@NotNull Context ctx) {
        Integer id = parseId(ctx);
        if(id == null) return;

        Optional<TeacherDTO> teacher = teacherDAO.get(id);
        if (teacher.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }

        teacherDAO.delete(teacher.get());
        ctx.status(HttpStatus.NO_CONTENT);
    }

    private void handleCreate(@NotNull Context ctx) {
        TeacherDTO teacher;

        try {
            teacher = ctx.bodyAsClass(TeacherDTO.class);
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            return;
        }

        int id = teacherDAO.create(
                new TeacherDTO(null, teacher.name(), teacher.surname())
        );

        TeacherDTO created =
                new TeacherDTO(id, teacher.name(), teacher.surname());

        ctx.status(HttpStatus.CREATED);
        ctx.json(created);
    }

    private void handleUpdate(@NotNull Context ctx) {
        Integer id = parseId(ctx);
        if(id == null) return;

        if (teacherDAO.get(id).isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }

        TeacherDTO teacher;
        try {
            teacher = ctx.bodyAsClass(TeacherDTO.class);
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            return;
        }

        TeacherDTO updated =
                new TeacherDTO(id, teacher.name(), teacher.surname());

        teacherDAO.update(updated);

        ctx.status(HttpStatus.OK);
        ctx.json(updated);
    }
}
