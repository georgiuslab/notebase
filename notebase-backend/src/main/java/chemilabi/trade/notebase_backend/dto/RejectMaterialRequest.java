package chemilabi.trade.notebase_backend.dto;

import chemilabi.trade.notebase_backend.model.enums.RejectionReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RejectMaterialRequest(
        @NotNull(message = "Rejection reason is required")
        RejectionReason reason,
        @Size(max = 1000, message = "Comment must be at most 1000 characters")
        String comment
) {}
