package chemilabi.trade.notebase_backend.admin.dto;

import chemilabi.trade.notebase_backend.admin.enums.AppRole;
import chemilabi.trade.notebase_backend.admin.enums.UserStatus;

import java.time.OffsetDateTime;

public record AdminUserListItemDto(
        String keycloakId,
        String email,
        String avatar,
        AppRole role,
        OffsetDateTime createdAt,
        UserStatus status
) {
    public AdminUserListItemDto(String keycloakId, String email, String avatar, AppRole role,
                                OffsetDateTime createdAt, boolean banned) {
        this(keycloakId, email, avatar, role, createdAt, banned ? UserStatus.BANNED : UserStatus.ACTIVE);
    }

    public AdminUserListItemDto withAvatar(String avatar) {
        return new AdminUserListItemDto(keycloakId, email, avatar, role, createdAt, status);
    }
}
