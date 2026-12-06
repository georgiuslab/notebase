package chemilabi.trade.notebase_backend.moderator.dto;

import chemilabi.trade.notebase_backend.dto.UserSummaryDto;

import java.time.LocalDateTime;
import java.util.Set;

public record ModerationMaterialDetailDto(
        Long id,
        String title,
        String description,
        String status,
        UserSummaryDto uploader,
        String subjectName,
        String faculty,
        Set<String> tags,
        LocalDateTime createdAt,
        String downloadUrl
)
{}
