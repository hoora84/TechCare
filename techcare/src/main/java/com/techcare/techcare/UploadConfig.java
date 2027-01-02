
package com.techcare.techcare;

import java.nio.file.Path;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class UploadConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        Path uploadDirectory =
                Path.of("uploads", "doctors").toAbsolutePath().normalize();

        registry.addResourceHandler("/uploads/doctors/**")
                .addResourceLocations(
                        uploadDirectory.toUri().toString()
                );
    }
}
