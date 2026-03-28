package com.gymsaas.auth.service;

import com.gymsaas.auth.dto.AuthResponse;
import com.gymsaas.auth.dto.LoginRequest;
import com.gymsaas.auth.dto.RefreshTokenRequest;
import com.gymsaas.auth.dto.RegisterGymRequest;
import com.gymsaas.auth.security.JwtTokenProvider;
import com.gymsaas.common.exception.ResourceNotFoundException;
import com.gymsaas.common.exception.UnauthorizedException;
import com.gymsaas.common.exception.ValidationException;
import com.gymsaas.gym.entity.Gym;
import com.gymsaas.gym.entity.GymSubscription;
import com.gymsaas.gym.entity.GymSubscriptionPlan;
import com.gymsaas.gym.enums.GymStatus;
import com.gymsaas.gym.enums.SubscriptionStatus;
import com.gymsaas.gym.repository.GymRepository;
import com.gymsaas.gym.repository.GymSubscriptionPlanRepository;
import com.gymsaas.gym.repository.GymSubscriptionRepository;
import com.gymsaas.user.entity.Role;
import com.gymsaas.user.entity.User;
import com.gymsaas.user.enums.UserRole;
import com.gymsaas.user.repository.RoleRepository;
import com.gymsaas.user.repository.UserRepository;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Core authentication service handling:
 * - Gym registration (creates gym + admin user atomically)
 * - Login (multi-tenant, scoped by gym slug)
 * - Refresh token
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final GymRepository gymRepository;
    private final GymSubscriptionPlanRepository gymSubscriptionPlanRepository;
    private final GymSubscriptionRepository gymSubscriptionRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    // ----------------------------------------------------------------
    // Register Gym (atomic: gym + admin user + trial subscription)
    // ----------------------------------------------------------------

    @Transactional
    public AuthResponse registerGym(RegisterGymRequest request) {
        // Validate uniqueness
        if (gymRepository.existsByEmail(request.getGymEmail())) {
            throw new ValidationException("A gym with this email already exists");
        }

        String slug = generateSlug(request.getGymName());

        // Create gym
        Gym gym = Gym.builder()
                .name(request.getGymName())
                .slug(slug)
                .email(request.getGymEmail())
                .phone(request.getGymPhone())
                .address(request.getGymAddress())
                .city(request.getGymCity())
                .state(request.getGymState())
                .status(GymStatus.ACTIVE)
                .build();

        gym = gymRepository.save(gym);
        log.info("New gym registered: {} ({})", gym.getName(), gym.getId());

        // Create trial subscription
        GymSubscriptionPlan plan = resolveSubscriptionPlan(request.getPlanId());
        GymSubscription subscription = GymSubscription.builder()
                .gymId(gym.getId())
                .plan(plan)
                .status(SubscriptionStatus.TRIAL)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(30))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        gymSubscriptionRepository.save(subscription);

        // Create GYM_ADMIN user
        Role adminRole = roleRepository.findByName(UserRole.GYM_ADMIN)
                .orElseThrow(() -> new IllegalStateException("GYM_ADMIN role not found in database"));

        if (userRepository.existsByGymIdAndEmail(gym.getId(), request.getAdminEmail())) {
            throw new ValidationException("Admin email already exists in this gym");
        }

        User adminUser = User.builder()
                .gymId(gym.getId())
                .role(adminRole)
                .firstName(request.getAdminFirstName())
                .lastName(request.getAdminLastName())
                .email(request.getAdminEmail())
                .phone(request.getAdminPhone())
                .passwordHash(passwordEncoder.encode(request.getAdminPassword()))
                .build();

        adminUser = userRepository.save(adminUser);
        log.info("Gym admin created: {} for gym {}", adminUser.getEmail(), gym.getId());

        // Generate tokens
        return buildAuthResponse(adminUser, gym);
    }

    // ----------------------------------------------------------------
    // Login
    // ----------------------------------------------------------------

    @Transactional
    public AuthResponse login(LoginRequest request) {
        // Resolve gym by slug
        Gym gym = gymRepository.findBySlug(request.getGymSlug())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Gym not found with slug: " + request.getGymSlug()));

        if (gym.getStatus() == GymStatus.SUSPENDED) {
            throw new UnauthorizedException("This gym account has been suspended");
        }

        // Find user within this gym
        User user = userRepository.findByGymIdAndEmail(gym.getId(), request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!user.isActive()) {
            throw new UnauthorizedException("Your account is inactive. Contact your admin.");
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        // Update last login
        user.setLastLoginAt(Instant.now());

        // Generate tokens
        AuthResponse response = buildAuthResponse(user, gym);

        // Store refresh token (hashed in practice, storing as-is for simplicity)
        user.setRefreshToken(response.getRefreshToken());
        user.setRefreshTokenExpiry(
                Instant.now().plusMillis(jwtTokenProvider.getRefreshTokenExpiryMs()));
        userRepository.save(user);

        log.info("User logged in: {} (gym: {})", user.getEmail(), gym.getId());
        return response;
    }

    // ----------------------------------------------------------------
    // Refresh Token
    // ----------------------------------------------------------------

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!jwtTokenProvider.validateToken(refreshToken)
                || !jwtTokenProvider.isRefreshToken(refreshToken)) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }

        String userId = jwtTokenProvider.getUserId(refreshToken);
        String gymId = jwtTokenProvider.getGymId(refreshToken);

        User user = userRepository.findByGymIdAndId(UUID.fromString(gymId), UUID.fromString(userId))
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        // Validate stored refresh token
        if (!refreshToken.equals(user.getRefreshToken())
                || user.getRefreshTokenExpiry() == null
                || Instant.now().isAfter(user.getRefreshTokenExpiry())) {
            throw new UnauthorizedException("Refresh token is invalid or expired. Please login again.");
        }

        Gym gym = gymRepository.findById(UUID.fromString(gymId))
                .orElseThrow(() -> new ResourceNotFoundException("Gym", "id", gymId));

        AuthResponse response = buildAuthResponse(user, gym);

        // Rotate refresh token
        user.setRefreshToken(response.getRefreshToken());
        user.setRefreshTokenExpiry(
                Instant.now().plusMillis(jwtTokenProvider.getRefreshTokenExpiryMs()));
        userRepository.save(user);

        return response;
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    private AuthResponse buildAuthResponse(User user, Gym gym) {
        String userId = user.getId().toString();
        String gymId = gym.getId().toString();
        String role = user.getRole().getName().name();

        String accessToken = jwtTokenProvider.generateAccessToken(
                userId, gymId, role, user.getEmail());
        String refreshToken = jwtTokenProvider.generateRefreshToken(userId, gymId);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(900)   // 15 minutes
                .user(AuthResponse.UserInfo.builder()
                        .id(userId)
                        .gymId(gymId)
                        .gymName(gym.getName())
                        .email(user.getEmail())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .role(role)
                        .build())
                .build();
    }

    private GymSubscriptionPlan resolveSubscriptionPlan(String planId) {
        if (StringUtils.isBlank(planId)) {
            // Default to first active plan (Starter)
            return gymSubscriptionPlanRepository.findAllByIsActiveTrue()
                    .stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException("No active subscription plans available"));
        }
        return gymSubscriptionPlanRepository.findById(UUID.fromString(planId))
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan", "id", planId));
    }

    private String generateSlug(String gymName) {
        String base = gymName.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();

        String slug = base;
        int counter = 1;
        while (gymRepository.existsBySlug(slug)) {
            slug = base + "-" + counter++;
        }
        return slug;
    }
}
