package com.petconnect.userservice.service;

import com.petconnect.userservice.dto.ChangeRoleRequest;
import com.petconnect.userservice.dto.ChangeStatusRequest;
import com.petconnect.userservice.dto.UpdateProfileRequest;
import com.petconnect.userservice.dto.UserResponse;
import com.petconnect.userservice.entity.User;
import com.petconnect.userservice.exception.UserNotFoundException;
import com.petconnect.userservice.mapper.UserMapper;
import com.petconnect.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper     userMapper;

    // ── Own profile ────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(UserDetails principal) {
        User user = findByEmail(principal.getUsername());
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse updateCurrentUser(UserDetails principal,
                                          UpdateProfileRequest request) {
        User user = findByEmail(principal.getUsername());

        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName()  != null) user.setLastName(request.getLastName());
        if (request.getPhone()     != null) user.setPhone(request.getPhone());
        if (request.getAddress()   != null) user.setAddress(request.getAddress());

        return userMapper.toResponse(userRepository.save(user));
    }

    // ── Admin: read user by id ─────────────────────────────────────────────

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userMapper.toResponse(findById(id));
    }

    // ── Admin: list all users ──────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    // ── Admin: change role ─────────────────────────────────────────────────

    @Transactional
    public UserResponse changeRole(Long id, ChangeRoleRequest request) {
        User user = findById(id);
        log.info("Admin changing role of user id={} to {}", id, request.getRole());
        user.setRole(request.getRole());
        return userMapper.toResponse(userRepository.save(user));
    }

    // ── Admin: change enabled status ───────────────────────────────────────

    @Transactional
    public UserResponse changeStatus(Long id, ChangeStatusRequest request) {
        User user = findById(id);
        log.info("Admin setting enabled={} for user id={}", request.getEnabled(), id);
        user.setEnabled(request.getEnabled());
        return userMapper.toResponse(userRepository.save(user));
    }

    // ── Admin: delete user ─────────────────────────────────────────────────

    @Transactional
    public void deleteUser(Long id) {
        User user = findById(id);
        log.info("Admin deleting user id={}", id);
        userRepository.delete(user);
    }

    // ── Internal helpers ──────────────────────────────────────────────────

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    private User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
    }
}
