package chemilabi.trade.notebase_backend.admin.dto;

import chemilabi.trade.notebase_backend.admin.enums.AppRole;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;

import java.time.LocalDateTime;

public record AuditLogDto(
        Long id,
        LocalDateTime createdAt,
        String actorEmail,
        AppRole actorRole,
        String actorRoleLabel,
        AuditAction action,
        String actionLabel,
        String target,
        String details
) {
    public AuditLogDto(Long id, LocalDateTime createdAt, String actorEmail, AppRole actorRole,
                       AuditAction action, String target, String details) {
        this(id, createdAt, actorEmail, actorRole,
                actorRole != null ? actorRole.getLabelKa() : null,
                action, action.getLabelKa(), target, details);
    }
}
