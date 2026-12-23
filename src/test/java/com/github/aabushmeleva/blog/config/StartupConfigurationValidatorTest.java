package com.github.aabushmeleva.blog.config;

import com.github.aabushmeleva.blog.listener.StartupConfigurationValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class StartupConfigurationValidatorTest {

    @TempDir
    Path tempDir;

    @Test
    void failsBeforeCreatingDatabaseWhenPasswordIsBlank() {
        SpringApplication app = new SpringApplication(EmptyConfiguration.class);
        app.addListeners(new StartupConfigurationValidator());

        assertThatThrownBy(() -> app.run(
                "--spring.datasource.url=jdbc:h2:file:" + tempDir.resolve("blog"),
                "--spring.datasource.password="))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("BLOG_DB_PASSWORD");

        assertThat(tempDir).isEmptyDirectory();
    }

    @Configuration
    static class EmptyConfiguration {
    }
}
