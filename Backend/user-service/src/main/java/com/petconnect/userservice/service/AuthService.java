package com.petconnect.userservice.service;

import com.petconnect.userservice.dto.AuthResponse;
import com.petconnect.userservice.dto.LoginRequest;
import com.petconnect.userservice.dto.RegisterRequest;
import com.petconnect.userservice.entity.Role;
import com.petconnect.userservice.entity.User;
import com.petconnect.userservice.exception.AccountDisabledException;
import com.petconnect.userservice.exception.EmailAlreadyExistsException;
import com.petconnect.userservice.repository.UserRepository;
import com.petconnect.userservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository      userRepository;
    private final PasswordEncoder     passwordEncoder;
    private final JwtService          jwtService;
    private final AuthenticationManager authenticationManager;

    // ── Registration ───────────────────────────────────────────────────────

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .address(request.getAddress())
                .role(resolveRole(request.getRole()))
                .enabled(true)
                .build();

        userRepository.save(user);
        log.info("Registered new user id={} email={}", user.getId(), user.getEmail());

        String token = jwtService.generateToken(user.getId(), user.getEmail(),
                user.getRole().name());
        return buildAuthResponse(token, user);
    }

    // ── Login ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // Delegates credential verification to DaoAuthenticationProvider (BCrypt check).
        // Throws BadCredentialsException on failure — handled globally.
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()));

        // Reload the full entity so we can include id/role in the token.
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();

        if (!user.getEnabled()) {
            throw new AccountDisabledException();
        }

        log.info("User id={} logged in", user.getId());

        String token = jwtService.generateToken(user.getId(), user.getEmail(),
                user.getRole().name());
        return buildAuthResponse(token, user);
    }

    // ── Helper ────────────────────────────────────────────────────────────

    private AuthResponse buildAuthResponse(String token, User user) {
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .build();
    }

    /**
     * Resolves the role for a new registration.
     * ADMIN cannot be self-assigned — falls back to USER.
     * Null input also defaults to USER.
     */
    private Role resolveRole(Role requested) {
        if (requested == null || requested == Role.ADMIN) {
            return Role.USER;
        }
        return requested;
    }
}
