package fr.univ_amu.fr.formation.m1info.gla;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MainTest {

    private static final String SERVER_PORT_KEY = "server_port";
    private final String originalServerPortOverride = System.getProperty(SERVER_PORT_KEY);

    @AfterEach
    void restoreProperties() {
        if (originalServerPortOverride == null) {
            System.clearProperty(SERVER_PORT_KEY);
        } else {
            System.setProperty(SERVER_PORT_KEY, originalServerPortOverride);
        }
    }

    @Test
    void resolvePort_shouldUseCommandLineEqualsSyntaxFirst() {
        assertThat(Main.resolvePort("--port=9090")).isEqualTo(9090);
    }

    @Test
    void resolvePort_shouldUseCommandLineSeparatedSyntax() {
        assertThat(Main.resolvePort("--port", "9091")).isEqualTo(9091);
    }

    @Test
    void resolvePort_shouldThrowWhenCommandLineValueIsNotNumeric() {
        assertThatThrownBy(() -> Main.resolvePort("--port=abc"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("command-line argument");
    }

    @Test
    void resolvePort_shouldThrowWhenCommandLineValueIsOutOfRange() {
        assertThatThrownBy(() -> Main.resolvePort("--port=70000"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("expected 1..65535");
    }

    @Test
    void resolvePort_shouldUseConfigurationWhenArgsDoNotContainPort() {
        System.setProperty(SERVER_PORT_KEY, "9191");
        assertThat(Main.resolvePort("--name", "demo")).isEqualTo(9191);
    }

    @Test
    void resolvePort_shouldFallbackToDefaultWhenConfigurationIsBlank() {
        System.setProperty(SERVER_PORT_KEY, "   ");
        assertThat(Main.resolvePort((String[]) null)).isEqualTo(8080);
    }

    @Test
    void resolvePort_shouldIgnoreInvalidPortFlagWithoutValue() {
        System.setProperty(SERVER_PORT_KEY, "8282");
        assertThat(Main.resolvePort("--port")).isEqualTo(8282);
    }
}
