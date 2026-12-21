package com.petconnect.lostandfound.security;

/**
 * Lightweight principal injected into the Spring Security context after JWT
 * validation.
 *
 * <p>Because this service has no local {@code users} table, there is no
 * {@code UserDetails} to load from a database.  Instead, the three values
 * relevant to this microservice are extracted directly from the validated token
 * and wrapped in this record.
 *
 * <p>Controllers obtain the current principal via
 * {@code @AuthenticationPrincipal JwtPrincipal principal}.
 *
 * @param userId the stable user ID used to link reports to their creator
 * @param email  user email (the JWT subject)
 * @param role   single role string, e.g. "USER" or "ADMIN"
 */
public record JwtPrincipal(Long userId, String email, String role) {
}
