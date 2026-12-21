package com.petconnect.lostandfound;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Entry point for the Lost &amp; Found microservice (MS2).
 *
 * <p>This service runs independently on port 8082 and owns its own MySQL
 * database {@code petconnect_lostandfound_db}.  It validates JWTs produced by
 * the User Service (MS1) using the shared secret – there is no runtime
 * dependency on MS1.
 */
@SpringBootApplication
@EnableConfigurationProperties
public class LostAndFoundApplication {

    public static void main(String[] args) {
        SpringApplication.run(LostAndFoundApplication.class, args);
    }
}
