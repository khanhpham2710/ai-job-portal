package com.khanh.job.user_service.service;

import com.khanh.job.domain.enums.user.OAuthProvider;
import com.khanh.job.user_service.entity.UserOAuthAccount;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserOAuthAccountQueryService {
    Optional<UserOAuthAccount> findByProviderAndProviderUserId(OAuthProvider provider, String providerUserId);

    List<UserOAuthAccount> findAllByUserId(UUID userId);

    boolean existsByProviderAndProviderUserId(OAuthProvider provider, String providerUserId);
}
