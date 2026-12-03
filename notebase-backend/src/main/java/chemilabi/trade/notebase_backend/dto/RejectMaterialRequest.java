package chemilabi.trade.notebase_backend.dto;

import chemilabi.trade.notebase_backend.model.enums.RejectionReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RejectMaterialRequest(
        @NotNull RejectionReason reason,
        @Size(max = 1000) String comment
) {}
