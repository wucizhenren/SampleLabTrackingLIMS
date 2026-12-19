package com.labtrack.sampletracking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SampleTrackingApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SampleTrackingApiApplication.class, args);
    }
}
