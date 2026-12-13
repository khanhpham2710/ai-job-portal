package com.khanh.job.user_service.service.impl;

import com.khanh.job.common.AppUserPrincipal;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.domain.enums.user.UserRole;
import com.khanh.job.domain.enums.user.UserStatus;
import com.khanh.job.exception.NotFoundException;
import com.khanh.job.user_service.dto.request.LoginRequest;
import com.khanh.job.user_service.dto.request.SignupRequest;
import com.khanh.job.user_service.dto.response.AuthResponse;
import com.khanh.job.user_service.dto.response.LoginResponse;
import com.khanh.job.user_service.entity.UserEntity;
import com.khanh.job.user_service.entity.UserSession;
import com.khanh.job.user_service.entity.specifications.UserSessionSpecification;
import com.khanh.job.user_service.mapper.UserMapper;
import com.khanh.job.user_service.repository.UserRepository;
import com.khanh.job.user_service.repository.UserSessionRepository;
import com.khanh.job.user_service.security.CustomUserDetailsService;
import com.khanh.job.user_service.service.AuthService;
import com.khanh.job.user_service.service.JwtService;
import com.khanh.job.user_service.service.UserQueryService;
import com.khanh.job.utils.CurrentUser;
import com.khanh.job.utils.UUIDGenerator;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;
    private final UserQueryService userQueryService;

    private final UserMapper userMapper;

    private final UserSessionRepository userSessionRepository;

    @Override
    @Transactional
    public AuthResponse signup(SignupRequest req) {

        if (userQueryService.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException(MessageConstant.EMAIL_EXISTS);
        }

        if (req.getRole() == UserRole.ROLE_ADMIN) {
            throw new IllegalArgumentException(MessageConstant.CAN_NOT_SELF_ASSIGN_ADMIN);
        }

        String encodedPassword =
                Objects.requireNonNull(passwordEncoder.encode(req.getPassword()), "Encoded password must not be null");

        UUID userId = UUIDGenerator.generateUUID();

        setUserIdToRequestContext(userId);

        UserEntity user = UserEntity.builder()
                .fullName(req.getFullName())
                .email(req.getEmail())
                .password(encodedPassword)
                .role(req.getRole())
                .phone(req.getPhone())
                .lastLogin(Instant.now())
                .status(UserStatus.ACTIVE)
                .build();

        user.setId(userId);

        UserEntity savedUser = userRepository.add(user);

        return AuthResponse.builder().user(userMapper.toResponse(savedUser)).build();
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest req, String deviceInfo, String ipAddress) {
        UserEntity user = userQueryService
                .findByEmail(req.getEmail())
                .orElseThrow(() -> new NotFoundException(MessageConstant.ERROR_USER_NOT_FOUND));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BadCredentialsException("Token does not match session");
        }

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException(MessageConstant.ERROR_AUTH_INVALID_CREDENTIALS);
        }

        UserDetails userDetails = user.toUserDetail();

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Instant now = Instant.now();

        userSessionRepository
                .findAll(UserSessionSpecification.active(user.getId(), now))
                .forEach(s -> s.revoke(now));

        UserSession userSession = userSessionRepository.save(UserSession.builder()
                .user(user)
                .deviceInfo(deviceInfo)
                .ipAddress(ipAddress)
                .createdAt(now)
                .lastUsedAt(now)
                .expireAt(now.plus(jwtService.getRefreshTokenTls()))
                .build());

        String accessToken = jwtService.generateAccessToken(user.getId(), userDetails, userSession.getId());
        String refreshToken = jwtService.generateRefreshToken(user.getId(), userSession.getId());

        user.setLastLogin(now);
        setUserIdToRequestContext(user.getId());
        userRepository.update(user);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(userMapper.toResponse(user))
                .build();
    }

    @Override
    @Transactional
    public void logout() {
        AppUserPrincipal currentUser = CurrentUser.getLoginUser();
        Instant now = Instant.now();

        userSessionRepository
                .findAll(UserSessionSpecification.active(currentUser.userId(), now))
                .forEach(s -> s.revoke(now));
    }

    @Override
    @Transactional
    public LoginResponse refresh(String refreshToken) {
        var parsed = jwtService.parseRefreshToken(refreshToken);

        Instant now = Instant.now();

        // khóa lạc quan để chuyển sang rotation refresh token
        UserSession session = userSessionRepository
                .findWithLockById(parsed.sessionId())
                .filter(s -> s.isActive(now))
                .orElseThrow(() -> new BadCredentialsException("Session revoked or expired"));

        UserEntity user = session.getUser();
        if (!user.getId().equals(parsed.userId())) {
            throw new BadCredentialsException("Token does not match session");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BadCredentialsException("User is not active");
        }

        session.setLastUsedAt(now);

        return LoginResponse.builder()
                .accessToken(jwtService.generateAccessToken(user.getId(), user.toUserDetail(), session.getId()))
                .refreshToken(refreshToken)
                .user(userMapper.toResponse(user))
                .build();
    }

    private void setUserIdToRequestContext(UUID userId) {
        var requestAttributes = RequestContextHolder.getRequestAttributes();

        if (requestAttributes instanceof ServletRequestAttributes attributes) {
            attributes.getRequest().setAttribute("userId", userId.toString());
        }
    }
}
