package chemilabi.trade.api_gateway.filter;

import lombok.extern.slf4j.Slf4j;
import notebase.common.lib.constants.AuthRedisKeys;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import org.springframework.web.server.WebSession;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Slf4j
@Component
public class RevokedSessionWebFilter implements WebFilter {

    private final ReactiveStringRedisTemplate redisTemplate;

    public RevokedSessionWebFilter(ReactiveStringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    @NonNull
    public Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .filter(Authentication::isAuthenticated)
                .flatMap(auth -> {
                    String userId = extractUserId(auth);
                    if (userId == null || userId.isBlank()) {
                        return chain.filter(exchange);
                    }

                    return redisTemplate.hasKey(AuthRedisKeys.BAN_KEY_PREFIX + userId)
                            .flatMap(isBanned -> {
                                if (Boolean.TRUE.equals(isBanned)) {
                                    return reject(exchange, "Account is blocked");
                                }

                                Instant issuedAt = extractIssuedAt(auth);
                                if (issuedAt == null) {
                                    return chain.filter(exchange);
                                }

                                return redisTemplate.opsForValue().get(AuthRedisKeys.REVOKE_KEY_PREFIX + userId)
                                        .flatMap(revokedAfterStr -> {
                                            Long revokedAfterMillis = parseRevokedAfterMillis(revokedAfterStr, userId);
                                            if (revokedAfterMillis != null && issuedAt.toEpochMilli() < revokedAfterMillis) {
                                                return reject(exchange, "Session revoked");
                                            }
                                            return chain.filter(exchange);
                                        })
                                        .switchIfEmpty(chain.filter(exchange));
                            });
                })
                .switchIfEmpty(chain.filter(exchange));
    }

    private String extractUserId(Authentication auth) {
        Object principal = auth.getPrincipal();
        if (principal instanceof Jwt jwt) {
            return jwt.getSubject();
        }
        if (principal instanceof OAuth2User oauth2User) {
            Object sub = oauth2User.getAttributes().get("sub");
            if (sub != null) {
                return sub.toString();
            }
        }
        return auth.getName();
    }

    private Instant extractIssuedAt(Authentication auth) {
        Object principal = auth.getPrincipal();
        if (principal instanceof Jwt jwt) {
            return jwt.getIssuedAt();
        }
        if (principal instanceof OidcUser oidcUser) {
            return oidcUser.getIssuedAt();
        }
        return null;
    }

    private Mono<Void> reject(ServerWebExchange exchange, String message) {
        return exchange.getSession()
                .flatMap(WebSession::invalidate)
                .then(Mono.defer(() -> {
                    var response = exchange.getResponse();
                    response.setStatusCode(HttpStatus.UNAUTHORIZED);
                    response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                    byte[] bytes = ("{\"error\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
                    return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
                }));
    }

    private Long parseRevokedAfterMillis(String revokedAfterStr, String userId) {
        if (revokedAfterStr == null || revokedAfterStr.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(revokedAfterStr);
        } catch (NumberFormatException ex) {
            log.warn("Invalid revokedAfter value '{}' in Redis for userId={}", revokedAfterStr, userId, ex);
            return null;
        }
    }
}