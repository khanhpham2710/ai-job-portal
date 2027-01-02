package com.khanh.job.user_service.service.impl;

import com.khanh.job.common.AppUserPrincipal;
import com.khanh.job.common.MessageConstant;
import com.khanh.job.domain.enums.user.OAuthProvider;
import com.khanh.job.domain.enums.user.UserRole;
import com.khanh.job.domain.enums.user.UserStatus;
import com.khanh.job.exception.HttpException;
import com.khanh.job.exception.NotFoundException;
import com.khanh.job.exception.ValidationException;
import com.khanh.job.user_service.dto.request.AuthRequests.*;
import com.khanh.job.user_service.dto.request.MfaRequest;
import com.khanh.job.user_service.dto.response.AuthResponse;
import com.khanh.job.user_service.dto.response.LoginResponse;
import com.khanh.job.user_service.entity.*;
import com.khanh.job.user_service.entity.specifications.UserSessionSpecification;
import com.khanh.job.user_service.mapper.UserMapper;
import com.khanh.job.user_service.repository.RefreshTokenRepository;
import com.khanh.job.user_service.repository.UserOAuthAccountRepository;
import com.khanh.job.user_service.repository.UserRepository;
import com.khanh.job.user_service.repository.UserSessionRepository;
import com.khanh.job.user_service.service.*;
import com.khanh.job.utils.CurrentUser;
import com.khanh.job.utils.UUIDGenerator;
import com.khanh.job.utils.service.RedisService;
import com.khanh.job.utils.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String INVALID_REFRESH_TOKEN = "Invalid or expired refresh token";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserQueryService userQueryService;
    private final RoleQueryService roleQueryService;
    private final UserOAuthAccountQueryService userOAuthAccountQueryService;
    private final UserEmailBloomFilter userEmailBloomFilter;

    private final UserMapper userMapper;

    private final EncryptionService encryptionService;
    private final TotpUtil totpUtil;

    private final UserSessionRepository userSessionRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserOAuthAccountRepository userOAuthAccountRepository;

    private final SessionService sessionService;

    private final OTPService otpService;

    private final EmailService emailService;
    private final RedisService redisService;

    private final HttpServletRequest request;

    @Value("${application.security.max-login-attempts:5}")
    private int maxLoginAttempts;

    @Value("${application.security.lockout-duration-minutes:30}")
    private int lockoutDurationMinutes;

    @Value("${application.security.mfaTokenExpiration}")
    private long mfaTokenExpiration;

    private final ObjectMapper objectMapper;

    private static final String OAUTH_CODE_PREFIX = "oauth:code:";

    @Override
    @Transactional
    public AuthResponse signup(SignupRequest req) {
        if (userEmailBloomFilter.existsByEmail(req.getEmail())) {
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

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                userEmailBloomFilter.addEmail(savedUser.getEmail());
            }
        });

        String otp = otpService.generateAndStoreOtp(user.getEmail(), OTPService.OtpType.EMAIL_VERIFICATION);
        emailService.sendOtpEmail(
                user.getEmail(), user.getFullName(), otp, "Please use the code below to verify your email address.");

        return AuthResponse.builder().user(userMapper.toResponse(savedUser)).build();
    }

    // ------------------------------------------------------------------- login

    /**
     * Mỗi lần login = 1 session mới (1 thiết bị) + 1 refresh token đầu tiên của session đó.
     */
    @Override
    @Transactional(noRollbackFor = BadCredentialsException.class)
    public LoginResponse login(LoginRequest req) {
        UserEntity user = userQueryService
                .findByEmailWithRoles(req.getEmail())
                .orElseThrow(() -> new NotFoundException(MessageConstant.ERROR_USER_NOT_FOUND));

        String userPassword = user.getPassword();

        if (userPassword.isBlank()) {
            throw new ValidationException(
                    "This account does not have a password. Please use OAuth login or reset your password.");
        }

        if (!passwordEncoder.matches(req.getPassword(), userPassword)) {
            handleFailedLogin(user);

            throw new BadCredentialsException(MessageConstant.ERROR_AUTH_INVALID_CREDENTIALS);
        }

        return handleLoginUser(user);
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

    @Transactional
    public String verifyEmail(VerifyEmailRequest request) {
        boolean valid =
                otpService.validateOtp(request.getEmail(), request.getOtp(), OTPService.OtpType.EMAIL_VERIFICATION);
        if (!valid) {
            throw new BadCredentialsException("Invalid or expired OTP");
        }

        UserEntity user = userQueryService.findByEmailOrElseThrow(request.getEmail());

        user.setEmailVerified(true);

        emailService.sendWelcomeEmail(user.getEmail(), user.getFullName());

        return "Email verified successfully!!";
    }

    @Transactional
    public String resendOtp(ResendOtpRequest request) {
        UserEntity user = userQueryService.findByEmailOrElseThrow(request.getEmail());

        if (user.isEmailVerified()) {
            throw new HttpException(HttpStatus.CONFLICT, "Email is already verified");
        }

        String otp = otpService.generateAndStoreOtp(user.getEmail(), OTPService.OtpType.EMAIL_VERIFICATION);
        emailService.sendOtpEmail(
                user.getEmail(), user.getFullName(), otp, "Please use the code below to verify your email address");

        return "OTP sent to your email";
    }

    @Transactional
    public String forgotPassword(ForgotPasswordRequest request) {
        userQueryService.findByEmail(request.getEmail()).ifPresent(user -> {
            String otp = otpService.generateAndStoreOtp(user.getEmail(), OTPService.OtpType.PASSWORD_RESET);
            emailService.sendOtpEmail(user.getEmail(), user.getFullName(), otp, "Use this code to reset the password.");
        });

        return "If an account with that email exists, a reset code has been sent.";
    }

    @Transactional
    public String resetPassword(ResetPasswordRequest request) {
        boolean valid = otpService.validateOtp(request.getEmail(), request.getOtp(), OTPService.OtpType.PASSWORD_RESET);
        if (!valid) {
            throw new BadCredentialsException("Invalid or expired OTP");
        }

        UserEntity user = userQueryService.findByEmailOrElseThrow(request.getEmail());

        String encodedPassword = Objects.requireNonNull(
                passwordEncoder.encode(request.getNewPassword()), "Encoded password must not be null");

        user.setPassword(encodedPassword);
        refreshTokenRepository.revokeAllUserTokens(user);

        return "Password reset successful";
    }

    @Override
    @Transactional
    public LoginResponse loginOAuth2(String provider, OAuth2User principal) {
        OAuthProvider providerEnum = OAuthProvider.getProvider(provider);

        String providerUserId = OAuthProvider.getProviderUserId(providerEnum, principal);

        String email = principal.getAttribute("email");
        String fullName = Optional.ofNullable(principal.getAttribute("name"))
                .map(Object::toString)
                .filter(name -> !name.isBlank())
                .orElseGet(() -> Optional.ofNullable(principal.getAttribute("login"))
                        .map(Object::toString)
                        .orElse("Unknown"));

        if (providerUserId == null || providerUserId.isBlank()) {
            throw new ValidationException("Missing OAuth provider user ID");
        }

        if (email == null || email.isBlank()) {
            throw new ValidationException("OAuth provider did not return email");
        }

        Optional<UserOAuthAccount> oauthAccount =
                userOAuthAccountQueryService.findByProviderAndProviderUserId(providerEnum, providerUserId);

        UserEntity user;

        if (oauthAccount.isPresent()) {
            user = oauthAccount.get().getUser();

        } else {
            if (!OAuthProvider.isEmailVerified(providerEnum, principal)) {
                throw new ValidationException("Your email must be verified by the OAuth provider");
            }

            Optional<UserEntity> existingUser = userQueryService.findByEmailWithRoles(email);

            if (existingUser.isEmpty()) {
                UserEntity newUser = UserEntity.builder()
                        .fullName(fullName)
                        .email(email)
                        .password("")
                        .lastLogin(Instant.now())
                        .status(UserStatus.ACTIVE)
                        .emailVerified(true)
                        .build();

                user = userRepository.add(newUser);
            } else {
                user = existingUser.get();
            }

            UserOAuthAccount newOAuthAccount = UserOAuthAccount.builder()
                    .user(user)
                    .provider(providerEnum)
                    .providerUserId(providerUserId)
                    .build();

            userOAuthAccountRepository.add(newOAuthAccount);
        }

        return handleLoginUser(user);
    }

    public LoginResponse exchangeOAuth2(String code) {
        String redisKey = getOAuth2RedisKey(code);

        Object loginResponse = redisService.get(redisKey);

        if (loginResponse == null) {
            throw new IllegalArgumentException("OAuth code is invalid or expired");
        }

        redisService.delete(redisKey);

        if (loginResponse instanceof LoginResponse response) {
            return response;
        }

        return objectMapper.convertValue(loginResponse, LoginResponse.class);
    }

    @Override
    public String getOAuth2RedisKey(String code) {
        return OAUTH_CODE_PREFIX + code;
    }

    @Override
    public LoginResponse verifyMfa(MfaRequest.VerificationMfaRequest request) {
        String email = redisService.getString(request.getMfaToken());

        if (email == null) throw new BadCredentialsException(MessageConstant.ERROR_AUTH_INVALID_CREDENTIALS);

        UserEntity user = userQueryService.findByEmailOrElseThrow(email);

        if (!user.isMfaEnabled()) {
            throw new RuntimeException("MFA is not enabled for user: " + email);
        }

        if (user.getMfaSecret() == null) {
            throw new RuntimeException("MFA secret is not set for user: " + email);
        }

        String decryptedSecret = encryptionService.decrypt(user.getMfaSecret());
        // secret, code
        if (!totpUtil.verifyCode(decryptedSecret, request.getCode())) {
            throw new RuntimeException("Invalid MFA code for user: " + email);
        }

        return handleLoginUser(user, true);
    }

    public Map<String, Boolean> checkEmailsExist(List<String> emails) {
        Map<String, Boolean> results = new HashMap<>();

        emails.forEach(email -> {
            results.computeIfAbsent(email, userEmailBloomFilter::existsByEmail);
        });

        return results;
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

    private void handleFailedLogin(UserEntity user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);

        if (attempts >= maxLoginAttempts) {
            user.setStatus(UserStatus.LOCKED);
            user.setLockExpiresAt(LocalDateTime.now().plusMinutes(lockoutDurationMinutes));
        }

        userRepository.update(user);
    }

    private LoginResponse handleLoginUser(UserEntity user, boolean isVerifyMfa) {
        if (UserStatus.LOCKED.equals(user.getStatus())) {
            throw new HttpException(HttpStatus.LOCKED, "User is locked");
        }

        if (!user.isEmailVerified()) {
            throw new BadCredentialsException("Please verify your email before logging in.");
        }

        if (UserStatus.INACTIVE.equals(user.getStatus())) {
            throw new BadCredentialsException("User is not active");
        }

        if (user.isMfaEnabled() && !isVerifyMfa) {
            // 1. Generate UUID
            String mfaToken = UUID.randomUUID().toString();

            // 2. Store it to redis cache
            redisService.setStringWithTTL(mfaToken, user.getEmail(), Duration.ofSeconds(mfaTokenExpiration));
            // 3. Response
            return LoginResponse.builder()
                    .mfaRequired(true)
                    .mfaVerified(false)
                    .mfaToken(mfaToken)
                    .build();
        }

        var authorizedDTO = UserEntity.getAuthorities(user.getRoles());
        UserDetails userDetails = user.toUserDetail(authorizedDTO.allAuthorities());

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Instant now = Instant.now();

        String deviceInfo = request.getHeader("User-Agent");
        String ipAddress = request.getRemoteAddr();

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
        user.setFailedLoginAttempts(0);
        user.setLockExpiresAt(null);
        setUserIdToRequestContext(user.getId());
        userRepository.update(user);

        return buildLoginResponse(user, accessToken, refresh.raw());
    }

    private LoginResponse handleLoginUser(UserEntity user) {
        return handleLoginUser(user, false);
    }
}
