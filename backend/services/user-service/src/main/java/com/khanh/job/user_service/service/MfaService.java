package com.khanh.job.user_service.service;

import com.khanh.job.user_service.dto.request.MfaRequest.*;
import com.khanh.job.user_service.dto.response.MfaSetupResponse;
import com.khanh.job.user_service.entity.UserEntity;
import com.khanh.job.utils.CurrentUser;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MfaService {
    private final UserQueryService userQueryService;

    private final TotpUtil totpUtil;
    private final EncryptionService encryptionService;

    @Transactional
    public MfaSetupResponse setupMfa()
            throws InvalidAlgorithmParameterException, NoSuchPaddingException, IllegalBlockSizeException,
                    NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {
        String email = CurrentUser.getLoginUser().email();
        if (email == null) throw new RuntimeException("Invalid email");

        UserEntity user = userQueryService.findByEmailOrElseThrow(email);

        // 1. Check if mfa is already enabled
        if (user.isMfaEnabled()) {
            throw new IllegalStateException("MFA already enabled for user");
        }

        // Generate the secret key and save (not yet enabled)
        String rawSecret = totpUtil.generateSecret();
        String encryptedSecret = encryptionService.encrypt(rawSecret);

        user.setMfaSecret(encryptedSecret);

        String otpAuthUri = totpUtil.buildOtpAuthUri(user.getEmail(), rawSecret);

        String qrCode = totpUtil.generateQRCodeBase64(otpAuthUri);

        return MfaSetupResponse.builder()
                .secret(rawSecret)
                .qrCodeUri(otpAuthUri)
                .qrCodeImage(qrCode)
                .build();
    }

    public MfaSetupResponse getMfaSetup() {
        String email = CurrentUser.getLoginUser().email();
        if (email == null) throw new RuntimeException("Invalid email");

        UserEntity user = userQueryService.findByEmailOrElseThrow(email);

        String encryptedSecret = user.getMfaSecret();

        if (encryptedSecret == null) {
            throw new RuntimeException("MFA secret not set for user");
        }

        String rawSecret = encryptionService.decrypt(encryptedSecret);

        String otpAuthUri = totpUtil.buildOtpAuthUri(user.getEmail(), rawSecret);

        String qrCode = totpUtil.generateQRCodeBase64(otpAuthUri);

        return MfaSetupResponse.builder()
                .secret(rawSecret)
                .qrCodeUri(otpAuthUri)
                .qrCodeImage(qrCode)
                .build();
    }

    @Transactional
    public boolean confirmMfa(MfaConfirmRequest confirmRequest) {
        String email = CurrentUser.getLoginUser().email();

        if (email == null) throw new RuntimeException("Invalid email");

        UserEntity user = userQueryService.findByEmailOrElseThrow(email);

        if (user.isMfaEnabled()) {
            throw new RuntimeException("MFA already enabled for user");
        }

        if (user.getMfaSecret() == null) {
            throw new RuntimeException("MFA secret not set for user");
        }

        String decryptedSecret = encryptionService.decrypt(user.getMfaSecret());

        if (!totpUtil.verifyCode(decryptedSecret, confirmRequest.getMfaCode())) {
            throw new RuntimeException("Invalid MFA code");
        }

        user.setMfaEnabled(true);
        return true;
    }

    @Transactional
    public boolean disableMfa(MfaConfirmRequest confirmRequest) {
        String email = CurrentUser.getLoginUser().email();

        if (email == null) throw new RuntimeException("Invalid email");

        UserEntity user = userQueryService.findByEmailOrElseThrow(email);

        if (!user.isMfaEnabled()) {
            throw new RuntimeException("MFA is currently disabled for user");
        }

        if (user.getMfaSecret() == null) {
            throw new RuntimeException("MFA secret not set for user");
        }

        String decryptedSecret = encryptionService.decrypt(user.getMfaSecret());

        if (!totpUtil.verifyCode(decryptedSecret, confirmRequest.getMfaCode())) {
            throw new RuntimeException("Invalid MFA code");
        }

        user.setMfaEnabled(false);
        return true;
    }
}
