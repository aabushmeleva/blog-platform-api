package com.github.aabushmeleva.blog.listener;

import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;

public class StartupConfigurationValidator implements ApplicationListener<ApplicationEnvironmentPreparedEvent> {

    private static final String PASSWORD_PROPERTY_NAME = "spring.datasource.password";
    private static final String PLACEHOLDER_PREFIX = "${";

    @Override
    public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
        if (isPasswordNotConfigured(event.getEnvironment())) {
            throw new IllegalStateException(
                    "Database password is not configured. Set the BLOG_DB_PASSWORD environment variable " +
                            "and start the application again");
        }
    }

    private static boolean isPasswordNotConfigured(Environment environment) {
        try {
            String password = environment.getProperty(PASSWORD_PROPERTY_NAME);
            return password == null || password.isEmpty() || password.isBlank() || password.contains(PLACEHOLDER_PREFIX);
        } catch (IllegalArgumentException e) {
            return true;
        }
    }
}
