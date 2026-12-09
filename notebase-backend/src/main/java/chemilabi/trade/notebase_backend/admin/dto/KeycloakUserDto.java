package chemilabi.trade.notebase_backend.admin.dto;

public record KeycloakUserDto(
        String id,
        String username,
        String email,
        boolean enabled
) {}
