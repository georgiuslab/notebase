package chemilabi.trade.notebase_backend.admin.dto;

import chemilabi.trade.notebase_backend.model.AuditLog;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;

import java.time.LocalDateTime;

public record AuditLogDto(
        Long id,
        LocalDateTime createdAt,
        ActorSummaryAdminLogs actor,
        AuditAction action,
        String actionLabel,
        String target,
        String details
) {
    public static AuditLogDto fromEntity(AuditLog log) {
        return new AuditLogDto(
                log.getId(),
                log.getCreatedAt(),
                ActorSummaryAdminLogs.fromEntity(log.getActor()),
                log.getAction(),
                log.getAction().getLabelKa(),
                log.getTarget(),
                log.getDetails()
        );
    }
}
