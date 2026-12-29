package com.khanh.job.user_service.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.user_service.dto.request.MfaRequest;
import com.khanh.job.user_service.dto.response.MfaSetupResponse;
import com.khanh.job.user_service.service.AuthService;
import com.khanh.job.user_service.service.MfaService;
import jakarta.validation.Valid;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mfa")
@RequiredArgsConstructor
public class MfaController extends BaseController {
    private final MfaService mfaService;
    private final AuthService authService;

    @PostMapping("/setup")
    public ApiResponse<MfaSetupResponse> setupMFA()
            throws InvalidAlgorithmParameterException, NoSuchPaddingException, IllegalBlockSizeException,
                    NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {
        MfaSetupResponse response = mfaService.setupMfa();
        return createSuccessResponse(response);
    }

    @GetMapping("/get-setup")
    public ApiResponse<MfaSetupResponse> getSetupMFA() {
        MfaSetupResponse response = mfaService.getMfaSetup();
        return createSuccessResponse(response);
    }

    @PostMapping("/confirm")
    public ApiResponse<String> confirmMfa(@Valid @RequestBody MfaRequest.MfaConfirmRequest confirmRequest) {
        boolean confirmed = mfaService.confirmMfa(confirmRequest);

        if (!confirmed) {
            return createSuccessResponse("Invalid MFA Code", HttpStatus.UNAUTHORIZED);
        }

        authService.logoutAll();

        return createSuccessResponse("MFA confirmed successfully");
    }

    @PostMapping("/disable")
    public ApiResponse<String> disableMfa(@Valid @RequestBody MfaRequest.MfaConfirmRequest confirmRequest) {
        boolean confirmed = mfaService.disableMfa(confirmRequest);

        if (!confirmed) {
            return createSuccessResponse("Invalid MFA Code", HttpStatus.UNAUTHORIZED);
        }

        return createSuccessResponse("MFA disabled successfully");
    }
}
