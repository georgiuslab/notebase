package chemilabi.trade.notebase_backend.moderator.dto;

import chemilabi.trade.notebase_backend.dto.UserSummaryDto;
import chemilabi.trade.notebase_backend.model.Report;

import java.time.LocalDateTime;

public record ReportSummaryDto(
        Long id,
        UserSummaryDto reporter,
        String reason,
        String details,
        String status,
        LocalDateTime createdAt
) {
    public static ReportSummaryDto fromEntity(Report report, String reporterAvatarUrl) {
        return new ReportSummaryDto(
                report.getId(),
                UserSummaryDto.fromEntity(report.getUser(), reporterAvatarUrl),
                report.getReason().name(),
                report.getDetails(),
                report.getStatus().name(),
                report.getCreatedAt()
        );
    }
}