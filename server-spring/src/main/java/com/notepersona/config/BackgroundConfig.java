package com.notepersona.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/** Turns on work in the background: the scheduler, one thread that writes notes, and one for the full sync. */
@Configuration
@EnableAsync
@EnableScheduling
public class BackgroundConfig {

    @Bean
    public ThreadPoolTaskExecutor noteExecutor() {
        return newExecutor("auto-note-");
    }

    @Bean
    public ThreadPoolTaskExecutor syncExecutor() {
        return newExecutor("full-sync-");
    }

    /** One thread, so there is never more than one task at the same time. */
    private ThreadPoolTaskExecutor newExecutor(String threadName) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setThreadNamePrefix(threadName);
        return executor;
    }
}
