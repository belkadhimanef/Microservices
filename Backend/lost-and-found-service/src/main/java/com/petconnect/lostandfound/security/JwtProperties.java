package com.petconnect.lostandfound.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Binds {@code jwt.*} properties from application.yml.
 *
 * <p>The secret must be identical to the one configured in the User Service so
 * that tokens issued there can be verified here.
 */
@Component
@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtProperties {

    private String secret;
    private long expirationMs;
}
