package com.github.aabushmeleva.blog.integration;

import com.github.aabushmeleva.blog.BlogApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class StartupConfigurationIntegrationTest {

    @TempDir
    private Path tempDir;

    @Test
    void failsBeforeCreatingDbWhenPasswordVariableIsMissing() throws Exception {
        ProcessBuilder processBuilder = appProcessBuilder();

        assertStartupRejected(processBuilder);
    }

    @Test
    void failsBeforeCreatingDbWhenPasswordArgumentIsEmpty() throws Exception {
        ProcessBuilder processBuilder = appProcessBuilder("--spring.datasource.password=");
        processBuilder.environment().put(DB_PASSWORD_VARIABLE, "test-password");

        assertStartupRejected(processBuilder);
    }

    // Test data and helper methods

    private static final String DB_PASSWORD_VARIABLE = "BLOG_DB_PASSWORD";
    private static final long TIMEOUT_SECONDS = 30;

    private ProcessBuilder appProcessBuilder(String... args) {
        List<String> command = new ArrayList<>(List.of(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-Duser.home=" + tempDir,
                "-cp", System.getProperty("java.class.path"),
                BlogApplication.class.getName()));
        command.addAll(List.of(args));

        ProcessBuilder builder = new ProcessBuilder(command)
                .directory(tempDir.toFile())
                .redirectErrorStream(true)
                .redirectOutput(tempDir.resolve("output.log").toFile());

        Map<String, String> env = builder.environment();
        env.remove(DB_PASSWORD_VARIABLE);
        env.keySet().removeIf(name -> name.startsWith("SPRING_"));
        env.put("SERVER_PORT", "0");

        return builder;
    }

    private void assertStartupRejected(ProcessBuilder processBuilder) throws IOException, InterruptedException {
        Process process = processBuilder.start();
        try {
            boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            String output = Files.readString(processBuilder.redirectOutput().file().toPath());

            assertThat(finished).as("application must stop on startup: %n%s", output).isTrue();
            assertThat(process.exitValue()).isNotZero();
            assertThat(output).contains("Database password is not configured", DB_PASSWORD_VARIABLE);
            assertThat(tempDir.resolve("blog-data")).doesNotExist();
        } finally {
            process.destroyForcibly().waitFor();
        }
    }
}
