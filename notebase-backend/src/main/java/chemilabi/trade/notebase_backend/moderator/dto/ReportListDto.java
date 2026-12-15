package chemilabi.trade.notebase_backend.moderator.dto;

import chemilabi.trade.notebase_backend.model.Report;

import java.time.LocalDateTime;

public record ReportListDto(
        Long id,
        Long materialId,
        String materialTitle,
        String reporter,
        String reason,
        String details,
        String status,
        LocalDateTime createdAt
) {
    public static ReportListDto fromEntity(Report report) {
        return new ReportListDto(
                report.getId(),
                report.getMaterial().getId(),
                report.getMaterial().getTitle(),
                report.getUser().getKeycloakId(),
                report.getReason().name(),
                report.getDetails(),
                report.getStatus().name(),
                report.getCreatedAt()
        );
    }
}
