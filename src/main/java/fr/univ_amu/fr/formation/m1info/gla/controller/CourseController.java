package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import io.javalin.Javalin;
import io.javalin.http.NotFoundResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CourseController must contain all routes
 * for managing Course
 */
public class CourseController {
    private final Javalin app;
    private final CourseService service;

    public CourseController(Javalin app, CourseService service) {
        this.service = service;
        this.app = app;
        routes();
    }

    private void routes() {
        this.app.post("/course/find", ctx -> {
            List<CourseDTO> listCourse = service.findCourseByName(ctx.formParam("name"));
            Map<String, Object> params = new HashMap<>();
            params.put("listCourses", listCourse);
            ctx.render("listcourses.jte", params);
        });

        this.app.get("/course/show", ctx -> {
            Integer id = Integer.parseInt(ctx.queryParam("id"));
            CourseDTO course = service.getCourseById(id)
                    .orElseThrow(() -> new NotFoundResponse("Course not found with id: " + id));
            Map<String, Object> params = new HashMap<>();
            params.put("course", course);
            ctx.render("fillmarks.jte", params);
        });
    }
}
