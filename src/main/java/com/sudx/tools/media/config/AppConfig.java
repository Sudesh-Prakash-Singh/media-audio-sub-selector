package com.sudx.tools.media.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
@EnableScheduling
public class AppConfig {

    @Bean
    public ExecutorService cmdThreadPool() {
        return Executors.newFixedThreadPool((int)Math.ceil((double)Runtime.getRuntime().availableProcessors()/2.));
    }
}
