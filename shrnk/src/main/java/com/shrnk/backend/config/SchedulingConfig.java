package com.shrnk.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Turns on Spring's scheduled-task support (the analytics rollup worker). Kept
 * as its own configuration so scheduling is easy to see and to disable in tests.
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
