package chemilabi.trade.notebase_backend.admin.dto;

import chemilabi.trade.notebase_backend.admin.model.UserBan;
import java.time.Instant;

public record UserBanResponseDto(
        Long id,
        String keycloakUserId,
        String actorId,
        Instant blockedAt,
        Instant blockedUntil,
        boolean permanent,
        boolean active,
        String reason
) {
    public static UserBanResponseDto fromEntity(UserBan ban) {
        return new UserBanResponseDto(
                ban.getId(),
                ban.getKeycloakUserId(),
                ban.getActor() != null ? ban.getActor().getKeycloakId() : null,
                ban.getBlockedAt(),
                ban.getBlockedUntil(),
                ban.isPermanent(),
                ban.isActive(),
                ban.getReason()
        );
    }
}