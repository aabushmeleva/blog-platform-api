package com.github.aabushmeleva.blog;

import com.github.aabushmeleva.blog.listener.StartupConfigurationValidator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BlogApplication {

    public static void main(String[] args) {

        SpringApplication app = new SpringApplication(BlogApplication.class);
        app.addListeners(new StartupConfigurationValidator());
        app.run(args);
    }
}
