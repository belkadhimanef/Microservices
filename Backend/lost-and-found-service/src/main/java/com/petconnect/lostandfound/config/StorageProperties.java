package com.petconnect.lostandfound.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Binds {@code storage.*} properties from application.yml.
 *
 * <p>{@code uploadDir} is the filesystem path where images are written.
 * {@code baseUrl} is the public URL prefix used to build the photo URL that is
 * stored in the database and returned in responses.
 */
@Component
@ConfigurationProperties(prefix = "storage")
@Getter
@Setter
public class StorageProperties {

    private String uploadDir;
    private String baseUrl;
}
