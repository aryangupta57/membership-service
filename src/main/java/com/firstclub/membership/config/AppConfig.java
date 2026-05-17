package com.firstclub.membership.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;

/**
 * Main application configuration.
 * Enables retry mechanism for handling optimistic locking failures.
 */
@Configuration
@EnableRetry
public class AppConfig {
}
