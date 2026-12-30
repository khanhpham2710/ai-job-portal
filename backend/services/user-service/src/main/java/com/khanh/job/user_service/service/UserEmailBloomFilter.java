package com.khanh.job.user_service.service;

import com.google.common.cache.CacheBuilder;
import com.google.common.hash.BloomFilter;
import com.google.common.hash.Funnels;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@SuppressWarnings("UnstableApiUsage")
@Component
@RequiredArgsConstructor
public class UserEmailBloomFilter {
    private static final int EXPECTED_INSERTIONS = 1_000_000;
    private static final double FALSE_POSITIVE_PROBABILITY = 0.01;

    private final ConcurrentMap<String, Boolean> cache = CacheBuilder.newBuilder()
            .maximumSize(10_000)
            .expireAfterWrite(Duration.ofMinutes(5))
            .<String, Boolean>build()
            .asMap();
    private final BloomFilter<CharSequence> bloomFilter = BloomFilter.create(
            Funnels.stringFunnel(StandardCharsets.UTF_8), EXPECTED_INSERTIONS, FALSE_POSITIVE_PROBABILITY);
    private final UserQueryService userQueryService;
    private volatile boolean ready;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional(readOnly = true)
    public void load() {
        try (Stream<String> emails = userQueryService.streamAllEmails()) {
            emails.forEach(this::addEmail);
        }
        ready = true;
    }

    public void addEmail(String email) {
        String key = normalize(email);
        bloomFilter.put(key);
        cache.put(key, true);
    }

    public void evict(String email) {
        cache.remove(normalize(email));
    }

    public boolean existsByEmail(String email) {
        String key = normalize(email);

        if (ready && !bloomFilter.mightContain(key)) {
            return false;
        }

        Boolean cached = cache.get(key);
        if (cached != null) {
            return cached;
        }

        boolean existing = userQueryService.existsByEmail(email);
        if (existing) {
            bloomFilter.put(key);
        }

        Boolean previous = cache.putIfAbsent(key, existing);
        return previous != null ? previous : existing;
    }

    private static String normalize(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}
