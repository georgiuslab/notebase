package chemilabi.trade.notebase_backend.moderator.dto;

import chemilabi.trade.notebase_backend.dto.UserSummaryDto;

import java.time.LocalDateTime;

public record PendingMaterialsDto(
        Long id,
        String title,
        String status,
        UserSummaryDto uploader,
        String subjectName,
        LocalDateTime createdAt,
        FileMeta fileMeta
) {}
