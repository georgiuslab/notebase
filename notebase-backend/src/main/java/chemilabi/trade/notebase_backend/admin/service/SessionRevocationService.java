package chemilabi.trade.notebase_backend.admin.service;

import notebase.common.lib.constants.AuthRedisKeys;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class SessionRevocationService {

    private static final Duration PERMANENT_BAN_TTL = Duration.ofHours(2);
    private static final Duration REVOKE_ENTRY_TTL = Duration.ofHours(1);

    private final StringRedisTemplate redisTemplate;

    public SessionRevocationService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void markBanned(String userId, Instant blockedUntil) {
        String key = AuthRedisKeys.BAN_KEY_PREFIX + userId;

        if (blockedUntil != null && !Instant.now().isBefore(blockedUntil)) {
            redisTemplate.delete(key);
            return;
        }

        Duration ttl = blockedUntil != null
                ? Duration.between(Instant.now(), blockedUntil)
                : PERMANENT_BAN_TTL;

        redisTemplate.opsForValue().set(key, "1", ttl);
    }

    public void clearBan(String userId) {
        redisTemplate.delete(AuthRedisKeys.BAN_KEY_PREFIX + userId);
    }

    public void revokeSessionsIssuedBefore(String userId, Instant revokedAt) {
        String key = AuthRedisKeys.REVOKE_KEY_PREFIX + userId;
        Instant effectiveRevokedAt = revokedAt != null ? revokedAt : Instant.now();
        String value = String.valueOf(effectiveRevokedAt.toEpochMilli());

        redisTemplate.opsForValue().set(key, value, REVOKE_ENTRY_TTL);
    }
}
