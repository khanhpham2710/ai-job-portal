package com.khanh.job.user_service.service.impl;

import com.khanh.job.common.AppUserPrincipal;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.domain.enums.user.UserRole;
import com.khanh.job.domain.enums.user.UserStatus;
import com.khanh.job.user_service.dto.request.LoginRequest;
import com.khanh.job.user_service.dto.request.SignupRequest;
import com.khanh.job.user_service.dto.response.AuthResponse;
import com.khanh.job.user_service.dto.response.LoginResponse;
import com.khanh.job.user_service.entity.RefreshToken;
import com.khanh.job.user_service.entity.Role;
import com.khanh.job.user_service.entity.UserEntity;
import com.khanh.job.user_service.entity.UserSession;
import com.khanh.job.user_service.entity.specifications.UserSessionSpecification;
import com.khanh.job.user_service.mapper.UserMapper;
import com.khanh.job.user_service.repository.RefreshTokenRepository;
import com.khanh.job.user_service.repository.UserRepository;
import com.khanh.job.user_service.repository.UserSessionRepository;
import com.khanh.job.user_service.service.AuthService;
import com.khanh.job.user_service.service.JwtService;
import com.khanh.job.user_service.service.RoleQueryService;
import com.khanh.job.user_service.service.UserQueryService;
import com.khanh.job.utils.CurrentUser;
import com.khanh.job.utils.UUIDGenerator;
import com.khanh.job.utils.service.SessionService;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String INVALID_REFRESH_TOKEN = "Invalid or expired refresh token";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserQueryService userQueryService;
    private final RoleQueryService roleQueryService;

    private final UserMapper userMapper;

    private final UserSessionRepository userSessionRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    private final SessionService sessionService;

    @Override
    @Transactional
    public AuthResponse signup(SignupRequest req) {
        if (userQueryService.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException(MessageConstant.EMAIL_EXISTS);
        }

        if (req.getRoles().contains(UserRole.ROLE_ADMIN)) {
            throw new IllegalArgumentException(MessageConstant.CAN_NOT_SELF_ASSIGN_ADMIN);
        }

        String encodedPassword =
                Objects.requireNonNull(passwordEncoder.encode(req.getPassword()), "Encoded password must not be null");

        UUID userId = UUIDGenerator.generateUUID();
        setUserIdToRequestContext(userId);

        Set<Role> roles = new HashSet<>(roleQueryService.findByEnum(req.getRoles()));

        UserEntity user = UserEntity.builder()
                .fullName(req.getFullName())
                .email(req.getEmail())
                .password(encodedPassword)
                .roles(roles)
                .phone(req.getPhone())
                .lastLogin(Instant.now())
                .status(UserStatus.ACTIVE)
                .build();
        user.setId(userId);

        UserEntity savedUser = userRepository.add(user);
        return AuthResponse.builder().user(userMapper.toResponse(savedUser)).build();
    }

    // ------------------------------------------------------------------- login

    /**
     * Mỗi lần login = 1 session mới (1 thiết bị) + 1 refresh token đầu tiên của session đó.
     */
    @Override
    @Transactional
    public LoginResponse login(LoginRequest req, String deviceInfo, String ipAddress) {
        UserEntity user = userQueryService
                .findByEmailWithRoles(req.getEmail())
                .orElseThrow(() -> new BadCredentialsException(MessageConstant.ERROR_AUTH_INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BadCredentialsException(MessageConstant.ERROR_AUTH_INVALID_CREDENTIALS);
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BadCredentialsException("User is not active");
        }

        var authorizedDTO = UserEntity.getAuthorities(user.getRoles());
        UserDetails userDetails = user.toUserDetail(authorizedDTO.allAuthorities());

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Instant now = Instant.now();

        UserSession userSession = userSessionRepository.save(UserSession.builder()
                .user(user)
                .deviceInfo(deviceInfo)
                .ipAddress(ipAddress)
                .createdAt(now)
                .lastUsedAt(now)
                .expireAt(now.plus(jwtService.getRefreshTokenTls()))
                .build());

        String accessToken =
                jwtService.generateAccessToken(user.getId(), userDetails, authorizedDTO, userSession.getId());
        IssuedRefreshToken refresh = issueRefreshToken(userSession, user.getId(), now);

        user.setLastLogin(now);
        setUserIdToRequestContext(user.getId());
        userRepository.update(user);

        return buildLoginResponse(user, accessToken, refresh.raw());
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {
        final JwtService.ParseRefreshTokenResult parsed;
        try {
            parsed = jwtService.parseRefreshToken(rawRefreshToken);
        } catch (BadCredentialsException ex) {
            return;
        }

        AppUserPrincipal currentUser = CurrentUser.getLoginUser();
        if (!parsed.userId().equals(currentUser.userId())) {
            throw new AuthenticationException(null) {};
        }

        userSessionRepository.findById(parsed.sessionId()).ifPresent(s -> {
            s.revoke(Instant.now());
            denylistAfterCommit(s.getId());
        });
    }

    @Override
    @Transactional
    public void logoutAll() {
        AppUserPrincipal currentUser = CurrentUser.getLoginUser();
        Instant now = Instant.now();

        userSessionRepository
                .findAll(UserSessionSpecification.active(currentUser.userId(), now))
                .forEach(s -> {
                    s.revoke(now);
                    denylistAfterCommit(s.getId());
                });
    }

    @Override
    @Transactional(noRollbackFor = BadCredentialsException.class)
    public LoginResponse refresh(String rawRefreshToken) {
        var parsed = jwtService.parseRefreshToken(rawRefreshToken);

        RefreshToken current = refreshTokenRepository
                .findWithLockByTokenHash(jwtService.hashToken(rawRefreshToken))
                .orElseThrow(() -> new BadCredentialsException(INVALID_REFRESH_TOKEN));

        UserSession session = current.getSession();
        Instant now = Instant.now();

        if (!session.getId().equals(parsed.sessionId())) {
            throw new BadCredentialsException(INVALID_REFRESH_TOKEN);
        }

        if (current.getConsumedAt() != null) {
            session.revoke(now);
            denylistAfterCommit(session.getId());
            throw new BadCredentialsException("Refresh token reuse detected");
        }

        boolean tokenExpired = !current.getExpiredAt().isAfter(now);
        if (current.getRevokedAt() != null || tokenExpired || !session.isActive(now)) {
            throw new BadCredentialsException(INVALID_REFRESH_TOKEN);
        }

        UserEntity user = session.getUser();
        if (user.getStatus() != UserStatus.ACTIVE) {
            session.revoke(now);
            throw new BadCredentialsException("User is not active");
        }

        // Rotate: consume token cũ, phát token mới, nối chuỗi bằng replacedById
        IssuedRefreshToken next = issueRefreshToken(session, user.getId(), now);

        current.setConsumedAt(now);
        current.setReplacedById(next.entity().getId());
        session.setLastUsedAt(now);

        var authorizedDTO = UserEntity.getAuthorities(roleQueryService.findByUserId(user.getId()));
        UserDetails userDetails = user.toUserDetail(authorizedDTO.allAuthorities());

        String accessToken = jwtService.generateAccessToken(user.getId(), userDetails, authorizedDTO, session.getId());

        return buildLoginResponse(user, accessToken, next.raw());
    }

    private record IssuedRefreshToken(String raw, RefreshToken entity) {}

    private IssuedRefreshToken issueRefreshToken(UserSession session, UUID userId, Instant now) {
        String raw = jwtService.generateRefreshToken(userId, session.getId());

        RefreshToken saved = refreshTokenRepository.save(RefreshToken.builder()
                .session(session)
                .tokenHash(jwtService.hashToken(raw))
                .createdAt(now)
                .expiredAt(session.getExpireAt())
                .build());

        return new IssuedRefreshToken(raw, saved);
    }

    private LoginResponse buildLoginResponse(UserEntity user, String accessToken, String rawRefreshToken) {
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawRefreshToken)
                .tokenType("Bearer")
                .expiresIn(String.valueOf(jwtService.getAccessTokenTls().toSeconds()))
                .refreshTokenExpiresIn(
                        String.valueOf(jwtService.getRefreshTokenTls().toSeconds()))
                .user(userMapper.toResponse(user))
                .build();
    }

    private void setUserIdToRequestContext(UUID userId) {
        var requestAttributes = RequestContextHolder.getRequestAttributes();

        if (requestAttributes instanceof ServletRequestAttributes attributes) {
            attributes.getRequest().setAttribute("userId", userId.toString());
        }
    }

    private void denylistAfterCommit(UUID sessionId) {
        Duration ttl = jwtService.getAccessTokenTls();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                sessionService.revoke(sessionId, ttl);
            }
        });
    }
}
