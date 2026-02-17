package fr.univ_amu.fr.formation.m1info.gla.view.apihttp;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.OptimisticLockConflictException;
import fr.univ_amu.fr.formation.m1info.gla.technical.FormulaParserErrorListener;
import fr.univ_amu.fr.formation.m1info.gla.view.RouteHandler;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;

import java.util.List;
import java.util.Optional;

@SuppressWarnings("java:S1075")
public class CourseController implements RouteHandler {
    private static final String COURSE_BASE_PATH = "/api/courses";
    private static final String ID_PATH_SUFFIX = "/{id}";
    private static final String COURSE_ID_PATH = COURSE_BASE_PATH + ID_PATH_SUFFIX;
    private static final String IF_MATCH_HEADER = "If-Match";
    private static final String ETAG_HEADER = "ETag";

    @Override
    public void registerRoutes(Javalin app, AppController controller) {
        app.get(COURSE_ID_PATH, ctx -> handleGetId(ctx, controller));
        app.get(COURSE_BASE_PATH, ctx -> handleGetAll(ctx, controller));
        app.delete(COURSE_ID_PATH, ctx -> handleDelete(ctx, controller));
        app.post(COURSE_BASE_PATH, ctx -> handleCreate(ctx, controller));
        app.put(COURSE_ID_PATH, ctx -> handleUpdate(ctx, controller));
    }

    private void handleGetId(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;

        Optional<CourseDTO> courseOpt = appController.getCourseById(id);
        if (courseOpt.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }

        CourseDTO course = courseOpt.get();
        setEtag(ctx, course.version());
        ctx.status(HttpStatus.OK).json(course);
    }

    private void handleGetAll(@NotNull Context ctx, AppController appController) {
        List<CourseDTO> courses = appController.getAllCourses();
        ctx.status(HttpStatus.OK).json(courses);
    }

    private void handleDelete(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;

        Optional<CourseDTO> courseOpt = appController.getCourseById(id);
        if (courseOpt.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        Long expectedVersion = parseIfMatchVersion(ctx);
        if (expectedVersion == null) return;
        CourseDTO course = courseOpt.get();
        if (course.version() != expectedVersion) {
            ctx.status(HttpStatus.PRECONDITION_FAILED);
            return;
        }
        try {
            appController.deleteCourse(id, expectedVersion);
            ctx.status(HttpStatus.NO_CONTENT);
        } catch (OptimisticLockConflictException e) {
            ctx.status(HttpStatus.CONFLICT);
        }
    }

    private void handleCreate(@NotNull Context ctx, AppController appController) {
        CourseDTO course = getCourseDTO(ctx, appController);
        if (course == null) return;

        CourseDTO request = new CourseDTO(
                null,
                course.name(),
                course.description(),
                course.credits(),
                course.formula(),
                course.supervisorId());
        CourseDTO created = appController.addCourse(request);
        setEtag(ctx, created.version());
        ctx.status(HttpStatus.CREATED).json(created);
    }

    private void handleUpdate(@NotNull Context ctx, AppController appController) {
        Integer id = parseId(ctx);
        if (id == null) return;
        Optional<CourseDTO> existingOpt = appController.getCourseById(id);
        if (existingOpt.isEmpty()) {
            ctx.status(HttpStatus.NOT_FOUND);
            return;
        }
        Long expectedVersion = parseIfMatchVersion(ctx);
        if (expectedVersion == null) return;
        CourseDTO existing = existingOpt.get();
        if (existing.version() != expectedVersion) {
            ctx.status(HttpStatus.PRECONDITION_FAILED);
            return;
        }
        CourseDTO course = getCourseDTO(ctx, appController);
        if (course == null) return;

        CourseDTO updated = new CourseDTO(
                id,
                course.name(),
                course.description(),
                course.credits(),
                course.formula(),
                course.supervisorId(),
                expectedVersion);
        CourseDTO persisted;
        try {
            persisted = appController.updateCourse(updated);
        } catch (OptimisticLockConflictException e) {
            ctx.status(HttpStatus.CONFLICT);
            return;
        }
        setEtag(ctx, persisted.version());
        ctx.status(HttpStatus.OK).json(persisted);
    }

    private Integer parseId(Context ctx) {
        try {
            return Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            return null;
        }
    }

    private boolean isUnknownTeacher(CourseDTO course, AppController appController) {
        if (course.supervisorId() == null) return false;
        return appController.getTeacherById(course.supervisorId()).isEmpty();
    }

    private boolean isInvalidFormula(CourseDTO course) {
        String formula = course.formula();
        if (formula == null || formula.isBlank()) {
            return true;
        }
        try {
            var lexer = new fr.univ_amu.fr.formation.m1info.gla.technical.FormulaLexer(
                    CharStreams.fromString(formula));
            var tokenStream = new CommonTokenStream(lexer);
            var parser = new fr.univ_amu.fr.formation.m1info.gla.technical.FormulaParser(tokenStream);
            parser.removeErrorListeners();
            parser.addErrorListener(new FormulaParserErrorListener());
            parser.expression();
            return parser.getCurrentToken().getType() != Token.EOF;
        } catch (Exception e) {
            return true;
        }
    }

    @Nullable
    private CourseDTO getCourseDTO(@NotNull Context ctx, AppController appController) {
        CourseDTO course;
        try {
            course = ctx.bodyAsClass(CourseDTO.class);
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            return null;
        }
        if (isUnknownTeacher(course, appController)) {
            ctx.status(HttpStatus.UNPROCESSABLE_CONTENT);
            return null;
        }
        if (isInvalidFormula(course)) {
            ctx.status(HttpStatus.UNPROCESSABLE_CONTENT);
            return null;
        }
        return course;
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
