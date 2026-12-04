package chemilabi.trade.notebase_backend.dto;

import chemilabi.trade.notebase_backend.model.enums.RejectionReason;

public record RejectionReasonDto(
        String code,
        String label
) {
    public static RejectionReasonDto from(RejectionReason reason) {
        return new RejectionReasonDto(reason.name(), reason.getLabelKa());
    }
}
