package com.grioteproject.platform.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Turns on {@code @Scheduled} for the jobs a module declares in its own infra. */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
