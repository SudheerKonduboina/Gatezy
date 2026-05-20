package com.gatezy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GatezyApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatezyApplication.class, args);
    }
}
