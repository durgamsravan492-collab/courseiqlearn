package com.courseiqlearn.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;

@Configuration
@EnableRetry
public class RetryConfig {
    // No explicit beans required for basic @Retryable support — using defaults
}

