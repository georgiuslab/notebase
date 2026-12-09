package chemilabi.trade.notebase_backend.admin.dto;

import chemilabi.trade.notebase_backend.admin.enums.AppRole;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(
        @NotNull AppRole role
) {}
