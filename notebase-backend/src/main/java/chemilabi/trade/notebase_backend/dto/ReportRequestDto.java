package chemilabi.trade.notebase_backend.dto;

import chemilabi.trade.notebase_backend.model.enums.ReportReason;

public record ReportRequestDto(
   ReportReason reportReason,
   String details
) {}
