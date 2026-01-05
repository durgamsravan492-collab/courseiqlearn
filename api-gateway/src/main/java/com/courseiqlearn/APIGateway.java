package com.courseiqlearn;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class APIGateway {
    public static void main(String[] args) {
        SpringApplication.run(APIGateway.class, args);
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("course-service", r -> r.path("/api/courses/**").uri("lb://course-service"))
                .route("payment-service", r -> r.path("/api/payments/**").uri("lb://payment-service"))
                .route("user-service", r -> r.path("/api/users/**").uri("lb://user-service"))
                .build();
    }
}