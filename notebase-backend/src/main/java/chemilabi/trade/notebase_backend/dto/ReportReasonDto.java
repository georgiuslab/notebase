package chemilabi.trade.notebase_backend.dto;

import chemilabi.trade.notebase_backend.model.enums.ReportReason;

public record ReportReasonDto(
        String code,
        String label
) {
    public static ReportReasonDto from(ReportReason reason) {
        return new ReportReasonDto(reason.name(), reason.getLabelKa());
    }
}
