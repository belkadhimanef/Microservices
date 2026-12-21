package com.petconnect.userservice;

import com.petconnect.userservice.dto.*;
import com.petconnect.userservice.entity.Role;
import com.petconnect.userservice.entity.User;
import com.petconnect.userservice.exception.UserNotFoundException;
import com.petconnect.userservice.mapper.UserMapperImpl;
import com.petconnect.userservice.repository.UserRepository;
import com.petconnect.userservice.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Spy  private UserMapperImpl userMapper = new UserMapperImpl();

    @InjectMocks private UserService userService;

    private User alice;

    @BeforeEach
    void setUp() {
        alice = User.builder()
                .id(1L).firstName("Alice").lastName("Smith")
                .email("alice@example.com").password("hash")
                .role(Role.USER).enabled(true).build();
    }

    @Test
    void getCurrentUser_returnsMappedResponse() {
        when(userRepository.findByEmail("alice@example.com"))
                .thenReturn(Optional.of(alice));

        UserResponse resp = userService.getCurrentUser(springPrincipal("alice@example.com"));

        assertThat(resp.getEmail()).isEqualTo("alice@example.com");
        assertThat(resp.getRole()).isEqualTo("USER");
    }

    @Test
    void updateCurrentUser_updatesFields() {
        when(userRepository.findByEmail("alice@example.com"))
                .thenReturn(Optional.of(alice));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setFirstName("Alicia");
        req.setPhone("0699999999");

        UserResponse resp = userService.updateCurrentUser(springPrincipal("alice@example.com"), req);

        assertThat(resp.getFirstName()).isEqualTo("Alicia");
        assertThat(resp.getPhone()).isEqualTo("0699999999");
        assertThat(resp.getLastName()).isEqualTo("Smith"); // unchanged
    }

    @Test
    void getUserById_notFound_throwsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void changeRole_updatesRole() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ChangeRoleRequest req = new ChangeRoleRequest();
        req.setRole(Role.VETERINARIAN);

        UserResponse resp = userService.changeRole(1L, req);

        assertThat(resp.getRole()).isEqualTo("VETERINARIAN");
    }

    @Test
    void changeStatus_disablesUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ChangeStatusRequest req = new ChangeStatusRequest();
        req.setEnabled(false);

        UserResponse resp = userService.changeStatus(1L, req);

        assertThat(resp.getEnabled()).isFalse();
    }

    @Test
    void deleteUser_notFound_throwsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser(99L))
                .isInstanceOf(UserNotFoundException.class);
    }

    // ── Helper ────────────────────────────────────────────────────────────

    private UserDetails springPrincipal(String email) {
        return org.springframework.security.core.userdetails.User.builder()
                .username(email).password("x").roles("USER").build();
    }
}
