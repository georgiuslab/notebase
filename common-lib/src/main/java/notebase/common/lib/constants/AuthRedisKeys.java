package notebase.common.lib.constants;

public final class AuthRedisKeys {
    private AuthRedisKeys() {}

    public static final String BAN_KEY_PREFIX = "auth:banned:";
    public static final String REVOKE_KEY_PREFIX = "auth:revoked_after:";
}