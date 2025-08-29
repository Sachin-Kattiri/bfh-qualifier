package com.username.bfh_qualifier;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class QualifierApplication {

    public static void main(String[] args) {
        SpringApplication.run(QualifierApplication.class, args);
    }

    @Bean
    public Runnable runner(QualifierService service) {
        return () -> service.runFlow(); // auto-run on startup
    }
}
