package com.cura;

import com.cura.service.NotificationService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class CuraApplication {
    public static void main(String[] args) {
        SpringApplication.run(CuraApplication.class, args);
    }

    @Bean
    public ApplicationRunner cleanupStaleNotificationsOnStartup(NotificationService notificationService) {
        return args -> {
            notificationService.cleanupStaleNotifications();
            System.out.println("Stale notifications cleaned up on startup.");
        };
    }

    @Bean
    public WebMvcConfigurer staticResourceConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                // Serve frontend files from the frontend directory
                registry.addResourceHandler("/frontend/**")
                    .addResourceLocations("file:../frontend/", "classpath:/static/frontend/")
                    .setCachePeriod(0);
            }
        };
    }
}
