package fr.univ_amu.fr.formation.m1info.gla.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConfigurationManagerTest {

    private static final String SERVER_PORT_KEY = "server_port";
    private static final String INLINE_PROPERTIES = "inline.properties";
    private final String originalServerPortOverride = System.getProperty(SERVER_PORT_KEY);

    @AfterEach
    void restoreSystemProperty() {
        if (originalServerPortOverride == null) {
            System.clearProperty(SERVER_PORT_KEY);
        } else {
            System.setProperty(SERVER_PORT_KEY, originalServerPortOverride);
        }
    }

    @Test
    void getProperty_shouldReadFromConfigurationFileWhenNoSystemOverride() {
        System.clearProperty(SERVER_PORT_KEY);

        assertThat(ConfigurationManager.getProperty(SERVER_PORT_KEY)).isNotBlank();
    }

    @Test
    void getProperty_shouldPreferSystemOverride() {
        System.setProperty(SERVER_PORT_KEY, "9191");

        assertThat(ConfigurationManager.getProperty(SERVER_PORT_KEY)).isEqualTo("9191");
    }

    @Test
    void loadProperties_shouldThrowWhenResourceIsMissing() {
        ClassLoader classLoader = new ClassLoader(Thread.currentThread().getContextClassLoader()) {
            @Override
            public java.io.InputStream getResourceAsStream(String name) {
                return null;
            }
        };

        assertThatThrownBy(() -> ConfigurationManager.loadProperties(classLoader, "missing.properties"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("unable to find");
    }

    @Test
    void loadProperties_shouldParseCustomResourceContent() {
        String content = "alpha=1\nbeta=two\n";
        ClassLoader classLoader = new ClassLoader(Thread.currentThread().getContextClassLoader()) {
            @Override
            public java.io.InputStream getResourceAsStream(String name) {
                if (INLINE_PROPERTIES.equals(name)) {
                    return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
                }
                return null;
            }
        };

        Properties properties = ConfigurationManager.loadProperties(classLoader, INLINE_PROPERTIES);

        assertThat(properties.getProperty("beta")).isEqualTo("two");
    }
}
