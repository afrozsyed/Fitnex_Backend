package com.gymsaas.user.service;

import com.gymsaas.common.exception.CrossTenantAccessException;
import com.gymsaas.common.exception.ResourceNotFoundException;
import com.gymsaas.common.exception.ValidationException;
import com.gymsaas.common.response.PagedResponse;
import com.gymsaas.common.tenant.TenantContext;
import com.gymsaas.user.dto.CreateUserRequest;
import com.gymsaas.user.dto.UserResponse;
import com.gymsaas.user.entity.Role;
import com.gymsaas.user.entity.User;
import com.gymsaas.user.enums.UserStatus;
import com.gymsaas.user.repository.RoleRepository;
import com.gymsaas.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        UUID gymId = currentGymId();

        if (userRepository.existsByGymIdAndEmail(gymId, request.getEmail())) {
            throw new ValidationException("A user with this email already exists in this gym");
        }

        Role role = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", request.getRole()));

        User user = User.builder()
                .gymId(gymId)
                .role(role)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .status(UserStatus.ACTIVE)
                .build();

        user = userRepository.save(user);
        log.info("User created: {} in gym {}", user.getEmail(), gymId);
        return toResponse(user);
    }

    public UserResponse getUserById(UUID userId) {
        UUID gymId = currentGymId();
        User user = userRepository.findByGymIdAndId(gymId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return toResponse(user);
    }

    public PagedResponse<UserResponse> getAllUsers(Pageable pageable) {
        return PagedResponse.of(
                userRepository.findAllByGymId(currentGymId(), pageable)
                        .map(this::toResponse));
    }

    @Transactional
    public void deactivateUser(UUID userId) {
        UUID gymId = currentGymId();
        User user = userRepository.findByGymIdAndId(gymId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        user.setStatus(UserStatus.INACTIVE);
        userRepository.save(user);
    }

    // ----------------------------------------------------------------

    private UUID currentGymId() {
        String id = TenantContext.getCurrentGymId();
        if (id == null) throw new CrossTenantAccessException();
        return UUID.fromString(id);
    }

    private UserResponse toResponse(User user) {
        UserResponse r = new UserResponse();
        r.setId(user.getId());
        r.setGymId(user.getGymId());
        r.setFirstName(user.getFirstName());
        r.setLastName(user.getLastName());
        r.setFullName(user.getFullName());
        r.setEmail(user.getEmail());
        r.setPhone(user.getPhone());
        r.setRole(user.getRole().getName());
        r.setStatus(user.getStatus());
        r.setProfilePicUrl(user.getProfilePicUrl());
        r.setLastLoginAt(user.getLastLoginAt());
        r.setCreatedAt(user.getCreatedAt());
        return r;
    }
}
