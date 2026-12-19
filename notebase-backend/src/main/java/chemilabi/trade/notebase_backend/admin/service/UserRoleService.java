package chemilabi.trade.notebase_backend.admin.service;

import chemilabi.trade.notebase_backend.admin.controller.KeycloakAdminClient;
import chemilabi.trade.notebase_backend.admin.dto.KeycloakRoleDto;
import chemilabi.trade.notebase_backend.admin.dto.KeycloakUserDto;
import chemilabi.trade.notebase_backend.admin.enums.AppRole;
import chemilabi.trade.notebase_backend.exception.UserNotFoundException;
import chemilabi.trade.notebase_backend.model.User;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import chemilabi.trade.notebase_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserRoleService {

    private final KeycloakAdminClient keycloakAdminClient;
    private final UserRepository userRepository;
    private final SessionRevocationService sessionRevocationService;
    private final AuditLogService auditLogService;

    private static final Set<String> MANAGED_ROLES = Set.of("USER", "MODERATOR", "ADMIN");

    @Transactional
    public void changeUserRole(String actorUserId, String targetUserId, AppRole newRole) {
        if (actorUserId.equals(targetUserId)) {
            throw new AccessDeniedException("საკუთარი როლის შეცვლა აკრძალულია");
        }

        User targetUser = userRepository.findByKeycloakId(targetUserId)
                .orElseThrow(() -> new UserNotFoundException("User with id: " + targetUserId + " not found"));
        AppRole oldRole = targetUser.getRole();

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

        List<KeycloakRoleDto> rolesToRemove = currentRoles.stream()
                .filter(r -> MANAGED_ROLES.contains(r.name()) && !r.name().equals(newRole.name()))
                .toList();

        boolean rolesChanged = !alreadyHasTarget || !rolesToRemove.isEmpty();

        if (!alreadyHasTarget) {
            keycloakAdminClient.addRealmRoleToUser(targetUserId, targetKeycloakRole);
        }

        for (KeycloakRoleDto role : rolesToRemove) {
            keycloakAdminClient.removeRealmRoleFromUser(targetUserId, role);
        }

        userRepository.updateRoleByKeycloakId(targetUserId, newRole);

        if (oldRole != newRole) {
            String oldLabel = oldRole != null ? oldRole.getLabelKa() : "-";
            auditLogService.log(actorUserId, AuditAction.CHANGE_ROLE, targetUser.getEmail(),
                    oldLabel + " → " + newRole.getLabelKa());
        }

        if (rolesChanged) {
            logoutSafely(targetUserId);
            Instant  now = Instant.now();
            sessionRevocationService.revokeSessionsIssuedBefore(targetUserId, now);
        }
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

    private void logoutSafely(String userId) {
        try {
            keycloakAdminClient.logoutUser(userId);
        } catch (Exception ex) {
            log.warn("Role changed for user {}, but failed to terminate active sessions via logout", userId, ex);
        }
    }
}