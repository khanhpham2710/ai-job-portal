package com.khanh.job.user_service.service.impl;

import com.khanh.job.domain.enums.user.OAuthProvider;
import com.khanh.job.user_service.entity.UserOAuthAccount;
import com.khanh.job.user_service.entity.specifications.UserOAuthAccountSpecification;
import com.khanh.job.user_service.repository.UserOAuthAccountRepository;
import com.khanh.job.user_service.service.UserOAuthAccountQueryService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserOAuthAccountQueryServiceImpl implements UserOAuthAccountQueryService {
    private final UserOAuthAccountRepository userOAuthAccountRepository;

    @Override
    public Optional<UserOAuthAccount> findByProviderAndProviderUserId(OAuthProvider provider, String providerUserId) {
        return userOAuthAccountRepository.findOne(UserOAuthAccountSpecification.byProvider(List.of(provider))
                .and(UserOAuthAccountSpecification.byProviderUserId(providerUserId))
                .and(UserOAuthAccountSpecification.fetchUserAuthorities()));
    }

    @Override
    public List<UserOAuthAccount> findAllByUserId(UUID userId) {
        return userOAuthAccountRepository.findAll(UserOAuthAccountSpecification.byUserId(userId));
    }

    @Override
    public boolean existsByProviderAndProviderUserId(OAuthProvider provider, String providerUserId) {
        return findByProviderAndProviderUserId(provider, providerUserId).isPresent();
    }
}
