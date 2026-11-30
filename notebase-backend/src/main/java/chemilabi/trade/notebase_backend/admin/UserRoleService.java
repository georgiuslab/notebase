package chemilabi.trade.notebase_backend.admin;

import chemilabi.trade.notebase_backend.admin.dto.KeycloakRoleDto;
import chemilabi.trade.notebase_backend.admin.dto.KeycloakUserDto;
import chemilabi.trade.notebase_backend.admin.userRole.AppRole;
import chemilabi.trade.notebase_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserRoleService {

    private final KeycloakAdminClient keycloakAdminClient;
    private final UserRepository userRepository;

    private static final Set<String> MANAGED_ROLES = Set.of("USER", "MODERATOR", "ADMIN");

    @Transactional
    public void changeUserRole(String actorUserId, String targetUserId, AppRole newRole) {
        if (actorUserId.equals(targetUserId)) {
            throw new AccessDeniedException("საკუთარი როლის შეცვლა აკრძალულია");
        }

        List<KeycloakRoleDto> currentRoles = keycloakAdminClient.getUserRealmRoles(targetUserId);
        boolean isCurrentlyAdmin = currentRoles.stream()
                .anyMatch(r -> AppRole.ADMIN.name().equals(r.name()));

        if (isCurrentlyAdmin && newRole != AppRole.ADMIN) {
            int adminCount = keycloakAdminClient.getUsersWithRealmRole(AppRole.ADMIN.name()).size();
            if (adminCount <= 1) {
                throw new IllegalStateException("სისტემაში ბოლო ადმინისტრატორის ჩამოქვეითება შეუძლებელია");
            }
        }

        KeycloakRoleDto targetKeycloakRole = keycloakAdminClient.getRealmRole(newRole.name());

        boolean alreadyHasTarget = currentRoles.stream()
                .anyMatch(r -> targetKeycloakRole.name().equals(r.name()));
        if (!alreadyHasTarget) {
            keycloakAdminClient.addRealmRoleToUser(targetUserId, targetKeycloakRole);
        }

        for (KeycloakRoleDto role : currentRoles) {
            if (MANAGED_ROLES.contains(role.name()) && !role.name().equals(newRole.name())) {
                keycloakAdminClient.removeRealmRoleFromUser(targetUserId, role);
            }
        }

        userRepository.updateRoleByKeycloakId(targetUserId, newRole);
    }

    public void assignInitialAdminIfNoneExists(String adminEmail) {
        List<KeycloakUserDto> existingAdmins = keycloakAdminClient.getUsersWithRealmRole(AppRole.ADMIN.name());
        if (!existingAdmins.isEmpty()) {
            return;
        }

        List<KeycloakUserDto> candidates = keycloakAdminClient.findUsersByEmail(adminEmail);
        if (candidates.isEmpty()) {
            return;
        }

        String userId = candidates.getFirst().id();
        KeycloakRoleDto adminRole = keycloakAdminClient.getRealmRole(AppRole.ADMIN.name());
        List<KeycloakRoleDto> currentRoles = keycloakAdminClient.getUserRealmRoles(userId);

        keycloakAdminClient.addRealmRoleToUser(userId, adminRole);
        for (KeycloakRoleDto role : currentRoles) {
            if (MANAGED_ROLES.contains(role.name()) && !AppRole.ADMIN.name().equals(role.name())) {
                keycloakAdminClient.removeRealmRoleFromUser(userId, role);
            }
        }
    }
}
