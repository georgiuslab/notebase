package chemilabi.trade.notebase_backend.admin.service;

import chemilabi.trade.notebase_backend.admin.controller.KeycloakAdminClient;
import chemilabi.trade.notebase_backend.exception.UserNotFoundException;
import chemilabi.trade.notebase_backend.model.User;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import chemilabi.trade.notebase_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserDeleteService {
    private final KeycloakAdminClient keycloakAdminClient;
    private final SessionRevocationService sessionRevocationService;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Transactional
    public void deleteUser(String userId, String actorId) {
        User user = userRepository.findById(userId).orElseThrow(
                () -> new UserNotFoundException("User with id: " + userId + " not found")
        );

        try {
            keycloakAdminClient.logoutUser(userId);
        } catch (Exception ex) {
            log.warn("Logout failed for user {}", userId, ex);
        }

        if (user.isDeleted()) return;

        String deletedEmail = user.getEmail();

        try {
            user.anonymize();
        } catch (Exception e) {
            throw new UserNotFoundException("User does not exist in Notebase DB");
        }

        keycloakAdminClient.deleteUser(userId);
        auditLogService.log(actorId, AuditAction.DELETE_USER, deletedEmail, null);

        sessionRevocationService.revokeSessionsIssuedBefore(userId, Instant.now());

    }
}
