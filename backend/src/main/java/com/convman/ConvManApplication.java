package com.convman;

import com.convman.common.config.CorsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(CorsProperties.class)
public class ConvManApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConvManApplication.class, args);
    }
}
