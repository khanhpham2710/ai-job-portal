package com.khanh.job.utils.service;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(name = "spring.data.redis.host")
@RequiredArgsConstructor
public class RedisService {
    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;

    public enum Action {
        SET,
        SET_WITH_TTL,
        GET,
        DELETE,
        HAS_KEY,
        SET_STRING,
        SET_STRING_WITH_TTL,
        GET_STRING,
        PUT_HASH,
        GET_HASH,
        PUSH_LIST,
        POP_LIST,
        LIST_SIZE
    }

    public void set(String key, Object value) {
        run(Action.SET, key, () -> redisTemplate.opsForValue().set(key, value));
    }

    public void setWithTTL(String key, Object value, Duration timeout) {
        run(Action.SET_WITH_TTL, key, () -> redisTemplate.opsForValue().set(key, value, timeout));
    }

    public @Nullable Object get(String key) {
        return call(
                        Action.GET,
                        key,
                        () -> Optional.ofNullable(redisTemplate.opsForValue().get(key)))
                .orElse(null);
    }

    public @Nullable Boolean delete(String key) {
        return call(Action.DELETE, key, () -> Optional.ofNullable(redisTemplate.delete(key)))
                .orElse(null);
    }

    /**
     * null nghĩa là Redis lỗi (khác với false = key không tồn tại).
     */
    public @Nullable Boolean hasKey(String key) {
        return call(Action.HAS_KEY, key, () -> Optional.ofNullable(redisTemplate.hasKey(key)))
                .orElse(null);
    }

    // === String operations với StringRedisTemplate (chuyên cho String) ===
    public void setString(String key, String value) {
        run(Action.SET_STRING, key, () -> stringRedisTemplate.opsForValue().set(key, value));
    }

    public void setStringWithTTL(String key, String value, Duration timeout) {
        run(
                Action.SET_STRING_WITH_TTL,
                key,
                () -> stringRedisTemplate.opsForValue().set(key, value, timeout));
    }

    public @Nullable String getString(String key) {
        return call(
                        Action.GET_STRING,
                        key,
                        () -> Optional.ofNullable(
                                stringRedisTemplate.opsForValue().get(key)))
                .orElse(null);
    }

    public void incrementWithTTL(String key, Duration duration) {
        Long value = stringRedisTemplate.opsForValue().increment(key);

        if (value != null && value == 1) {
            stringRedisTemplate.expire(key, duration);
        }
    }

    public Duration getRemainingTTL(String key) {
        Long ttl = stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);

        if (ttl == null || ttl < 0) {
            return Duration.ZERO;
        }

        return Duration.ofSeconds(ttl);
    }

    // === Hash operations (lưu object) ===
    public void putHash(String key, String hashKey, Object value) {
        run(Action.PUT_HASH, key, () -> redisTemplate.opsForHash().put(key, hashKey, value));
    }

    public @Nullable Object getHash(String key, String hashKey) {
        return call(
                        Action.GET_HASH,
                        key,
                        () -> Optional.ofNullable(redisTemplate.opsForHash().get(key, hashKey)))
                .orElse(null);
    }

    // === List operations ===
    public void pushToList(String key, Object value) {
        run(Action.PUSH_LIST, key, () -> redisTemplate.opsForList().rightPush(key, value));
    }

    public @Nullable Object popFromList(String key) {
        return call(
                        Action.POP_LIST,
                        key,
                        () -> Optional.ofNullable(redisTemplate.opsForList().leftPop(key)))
                .orElse(null);
    }

    public @Nullable Long getListSize(String key) {
        return call(
                        Action.LIST_SIZE,
                        key,
                        () -> Optional.ofNullable(redisTemplate.opsForList().size(key)))
                .orElse(null);
    }

    // === helpers ===
    private <T> Optional<T> call(Action op, String key, Supplier<Optional<T>> action) {
        try {
            return action.get();
        } catch (Exception ex) {
            log.error("Redis operation '{}' failed for key '{}'", op, key, ex);
            return Optional.empty();
        }
    }

    private void run(Action op, String key, Runnable action) {
        try {
            action.run();
        } catch (Exception ex) {
            log.error("Redis operation '{}' failed for key '{}'", op, key, ex);
        }
    }
}
