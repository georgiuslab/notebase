package chemilabi.trade.notebase_backend.admin.dto;

import chemilabi.trade.notebase_backend.model.User;

public record ActorSummaryAdminLogs(
        String keycloakId,
        String email,
        String firstName,
        String lastName,
        String role
) {
    public static ActorSummaryAdminLogs fromEntity(User user){
        return new ActorSummaryAdminLogs(
                user.getKeycloakId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole() != null ? user.getRole().name() : null
        );
    }
}
