package com.matvekan.afishaby.service;

import com.matvekan.afishaby.common.error.ConflictException;
import com.matvekan.afishaby.common.error.NotFoundException;
import com.matvekan.afishaby.domain.auth.RefreshToken;
import com.matvekan.afishaby.domain.user.Role;
import com.matvekan.afishaby.domain.user.User;
import com.matvekan.afishaby.domain.user.UserStatus;
import com.matvekan.afishaby.repository.RefreshTokenRepository;
import com.matvekan.afishaby.repository.RoleRepository;
import com.matvekan.afishaby.repository.UserRepository;
import com.matvekan.afishaby.security.JwtService;
import com.matvekan.afishaby.web.dto.auth.AuthResponse;
import com.matvekan.afishaby.web.dto.auth.CurrentUserResponse;
import com.matvekan.afishaby.web.dto.auth.LoginRequest;
import com.matvekan.afishaby.web.dto.auth.RefreshTokenRequest;
import com.matvekan.afishaby.web.dto.auth.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    @Value("${app.security.jwt.access-token-minutes}")
    private long accessTokenMinutes;

    @Value("${app.security.jwt.refresh-token-days}")
    private long refreshTokenDays;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().toLowerCase();

        userRepository.findByEmail(normalizedEmail).ifPresent(user -> {
            throw new ConflictException("User with this email already exists");
        });

        Role userRole = roleRepository.findByName("ROLE_USER")
            .orElseThrow(() -> new NotFoundException("Base role ROLE_USER is missing"));

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPhone(request.phone());
        user.setStatus(UserStatus.ACTIVE);
        user.addRole(userRole);

        userRepository.save(user);

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().toLowerCase();

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        User user = userRepository.findByEmail(normalizedEmail)
            .orElseThrow(() -> new NotFoundException("User not found"));

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
            .orElseThrow(() -> new NotFoundException("Refresh token not found"));

        if (!refreshToken.isActive(LocalDateTime.now())) {
            refreshToken.revoke();
            throw new ConflictException("Refresh token expired or revoked");
        }

        refreshToken.revoke();

        User user = refreshToken.getUser();
        return issueTokens(user);
    }

    @Transactional
    public void logout(String refreshTokenValue) {
        refreshTokenRepository.findByToken(refreshTokenValue).ifPresent(RefreshToken::revoke);
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse me(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new NotFoundException("User not found"));

        Set<String> roles = user.getRoles().stream().map(Role::getName).collect(java.util.stream.Collectors.toSet());

        return new CurrentUserResponse(
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getPhone(),
            user.getStatus().name(),
            roles
        );
    }

    private AuthResponse issueTokens(User user) {
        revokeAllActiveTokens(user.getId());

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshTokenValue = UUID.randomUUID().toString() + UUID.randomUUID();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(refreshTokenValue);
        refreshToken.setExpiresAt(LocalDateTime.now().plus(refreshTokenDays, ChronoUnit.DAYS));
        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(accessToken, refreshTokenValue, "Bearer", accessTokenMinutes * 60);
    }

    private void revokeAllActiveTokens(UUID userId) {
        refreshTokenRepository.findAllByUser_IdAndRevokedFalse(userId)
            .forEach(RefreshToken::revoke);
    }
}
