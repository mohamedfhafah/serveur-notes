package fr.univ_amu.fr.formation.m1info.gla;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.view.ConcreteWebView;
import fr.univ_amu.fr.formation.m1info.gla.view.handlers.HomeRouteHandler;
import io.javalin.testtools.JavalinTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;

class IntegrationTest {

    @Test
    void shouldStartAndServeHomeRoute() {
        // Mock Controller
        AppController mockController = Mockito.mock(AppController.class);

        // Setup View
        ConcreteWebView webView = new ConcreteWebView();
        webView.setController(mockController);
        webView.registerRouteHandler(new HomeRouteHandler());

        // Test with JavalinTest
        JavalinTest.test(webView.getJavalinApp(), (server, client) -> {
            var response = client.get("/");
            assertThat(response.code()).isEqualTo(200);
            assertThat(response.body().string()).contains("Serveur de Notes");
        });
    }
}
