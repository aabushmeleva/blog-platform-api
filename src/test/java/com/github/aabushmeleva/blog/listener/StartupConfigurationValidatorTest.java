package com.github.aabushmeleva.blog.listener;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.core.env.ConfigurableEnvironment;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StartupConfigurationValidatorTest {

    private final StartupConfigurationValidator validator = new StartupConfigurationValidator();

    @Test
    void acceptsConfiguredPassword() {
        ApplicationEnvironmentPreparedEvent event = eventWithPassword("secret");

        assertThatCode(() -> validator.onApplicationEvent(event))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @FieldSource("INVALID_PASSWORDS")
    void rejectsInvalidPassword(String password) {
        ApplicationEnvironmentPreparedEvent event = eventWithPassword(password);

        assertThatThrownBy(() -> validator.onApplicationEvent(event))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Database password is not configured");
    }

    // Test data and helper methods

    private static final List<String> INVALID_PASSWORDS = Arrays.asList(
            null,
            "",
            " ",
            "\t",
            "\n",
            "${BLOG_DB_PASSWORD}");

    private static ApplicationEnvironmentPreparedEvent eventWithPassword(String password) {
        ConfigurableEnvironment environment = mock(ConfigurableEnvironment.class);
        when(environment.getProperty("spring.datasource.password")).thenReturn(password);

        ApplicationEnvironmentPreparedEvent event = mock(ApplicationEnvironmentPreparedEvent.class);
        when(event.getEnvironment()).thenReturn(environment);
        return event;
    }
}
