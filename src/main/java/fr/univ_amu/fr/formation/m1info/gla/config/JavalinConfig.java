package fr.univ_amu.fr.formation.m1info.gla.config;

import fr.univ_amu.fr.formation.m1info.gla.Main;
import gg.jte.CodeResolver;
import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.resolve.DirectoryCodeResolver;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinJte;

import java.net.URI;
import java.nio.file.Path;
import java.util.Objects;

public class JavalinConfig {
    private Javalin app;

    public JavalinConfig(){
        this.initJavalin();
    }

    private void initJavalin() {
        try {
            URI templateDir = Objects.requireNonNull(Main.class.getResource("/templates/")).toURI();
            CodeResolver codeResolver = new DirectoryCodeResolver(Path.of(templateDir)); // This is the directory where your .jte files are located.
            TemplateEngine templateEngine = TemplateEngine.create(codeResolver, ContentType.Html); // Two choices: Plain or Html

            this.app = Javalin.create(config -> {
                config.fileRenderer(new JavalinJte(templateEngine));
                config.staticFiles.add("/public", Location.CLASSPATH);
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public Javalin getApp() {
        return app;
    }


}
