package com.petconnect.userservice;

import com.petconnect.userservice.dto.LoginRequest;
import com.petconnect.userservice.dto.RegisterRequest;
import com.petconnect.userservice.dto.AuthResponse;
import com.petconnect.userservice.entity.Role;
import com.petconnect.userservice.entity.User;
import com.petconnect.userservice.exception.AccountDisabledException;
import com.petconnect.userservice.exception.EmailAlreadyExistsException;
import com.petconnect.userservice.repository.UserRepository;
import com.petconnect.userservice.security.JwtService;
import com.petconnect.userservice.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository       userRepository;
    @Mock private JwtService           jwtService;
    @Mock private AuthenticationManager authManager;

    @Spy  private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @InjectMocks private AuthService authService;

    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setFirstName("Alice");
        registerRequest.setLastName("Smith");
        registerRequest.setEmail("alice@example.com");
        registerRequest.setPassword("Passw0rd!");
        registerRequest.setPhone("0612345678");
        registerRequest.setAddress("123 Main St");
    }

    // ── Registration ───────────────────────────────────────────────────────

    @Test
    void register_success_returnsToken() {
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u = User.builder()
                    .id(1L).firstName(u.getFirstName()).lastName(u.getLastName())
                    .email(u.getEmail()).password(u.getPassword())
                    .role(u.getRole()).enabled(true).build();
            return u;
        });
        when(jwtService.generateToken(anyLong(), anyString(), anyString()))
                .thenReturn("mock.jwt.token");

        AuthResponse response = authService.register(registerRequest);

        assertThat(response.getToken()).isEqualTo("mock.jwt.token");
        assertThat(response.getEmail()).isEqualTo("alice@example.com");
        assertThat(response.getRole()).isEqualTo("USER");
    }

    @Test
    void register_duplicateEmail_throwsException() {
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessageContaining("alice@example.com");
    }

    @Test
    void register_passwordIsEncrypted() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(jwtService.generateToken(anyLong(), anyString(), anyString()))
                .thenReturn("token");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        when(userRepository.save(captor.capture())).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            return User.builder().id(1L).firstName(u.getFirstName())
                    .lastName(u.getLastName()).email(u.getEmail())
                    .password(u.getPassword()).role(u.getRole()).enabled(true).build();
        });

        authService.register(registerRequest);

        String stored = captor.getValue().getPassword();
        assertThat(stored).isNotEqualTo("Passw0rd!");
        assertThat(passwordEncoder.matches("Passw0rd!", stored)).isTrue();
    }

    @Test
    void register_roleIsAlwaysUser() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(jwtService.generateToken(anyLong(), anyString(), anyString()))
                .thenReturn("token");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        when(userRepository.save(captor.capture())).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            return User.builder().id(1L).firstName(u.getFirstName())
                    .lastName(u.getLastName()).email(u.getEmail())
                    .password(u.getPassword()).role(u.getRole()).enabled(true).build();
        });

        authService.register(registerRequest);

        assertThat(captor.getValue().getRole()).isEqualTo(Role.USER);
    }

    // ── Login ──────────────────────────────────────────────────────────────

    @Test
    void login_validCredentials_returnsToken() {
        User user = User.builder().id(1L).email("alice@example.com")
                .firstName("Alice").lastName("Smith")
                .password("hashed").role(Role.USER).enabled(true).build();

        when(authManager.authenticate(any())).thenReturn(
                new UsernamePasswordAuthenticationToken("alice@example.com", null));
        when(userRepository.findByEmail("alice@example.com"))
                .thenReturn(Optional.of(user));
        when(jwtService.generateToken(1L, "alice@example.com", "USER"))
                .thenReturn("valid.jwt");

        AuthResponse response = authService.login(loginRequest("alice@example.com", "Passw0rd!"));

        assertThat(response.getToken()).isEqualTo("valid.jwt");
        assertThat(response.getUserId()).isEqualTo(1L);
    }

    @Test
    void login_invalidCredentials_throwsBadCredentials() {
        when(authManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("bad"));

        assertThatThrownBy(() -> authService.login(loginRequest("alice@example.com", "wrong")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void login_disabledAccount_throwsAccountDisabledException() {
        User disabled = User.builder().id(2L).email("bob@example.com")
                .firstName("Bob").lastName("Jones")
                .password("hash").role(Role.USER).enabled(false).build();

        when(authManager.authenticate(any())).thenReturn(
                new UsernamePasswordAuthenticationToken("bob@example.com", null));
        when(userRepository.findByEmail("bob@example.com"))
                .thenReturn(Optional.of(disabled));

        assertThatThrownBy(() -> authService.login(loginRequest("bob@example.com", "any")))
                .isInstanceOf(AccountDisabledException.class);
    }

    // ── Helper ────────────────────────────────────────────────────────────

    private LoginRequest loginRequest(String email, String password) {
        LoginRequest r = new LoginRequest();
        r.setEmail(email);
        r.setPassword(password);
        return r;
    }
}
