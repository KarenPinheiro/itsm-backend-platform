package com.karen.itsm.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

// This one annotation is what makes @Scheduled methods anywhere in the
// app actually run. Without it, @Scheduled is silently ignored - the
// method just never fires, with no error or warning.
@Configuration
@EnableScheduling
public class SchedulingConfig {
}