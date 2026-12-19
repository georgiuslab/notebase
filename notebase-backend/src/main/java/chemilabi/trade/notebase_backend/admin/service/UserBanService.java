package chemilabi.trade.notebase_backend.admin.service;

import chemilabi.trade.notebase_backend.admin.controller.KeycloakAdminClient;
import chemilabi.trade.notebase_backend.admin.dto.UserBanResponseDto;
import chemilabi.trade.notebase_backend.admin.enums.BanDuration;
import chemilabi.trade.notebase_backend.admin.model.UserBan;
import chemilabi.trade.notebase_backend.admin.repository.UserBanRepository;
import chemilabi.trade.notebase_backend.exception.UserNotFoundException;
import chemilabi.trade.notebase_backend.model.User;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import chemilabi.trade.notebase_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserBanService {

    private final KeycloakAdminClient keycloakAdminClient;
    private final UserBanRepository userBanRepository;
    private final UserRepository userRepository;
    private final SessionRevocationService sessionRevocationService;
    private final AuditLogService auditLogService;

    @Transactional
    public void banUser(String keycloakUserId, BanDuration banDuration, String reason, String actorUserId) {
        userBanRepository.findFirstByKeycloakUserIdAndActiveTrueOrderByBlockedAtDesc(keycloakUserId)
                .ifPresent(existing -> {
                    existing.setActive(false);
                    userBanRepository.save(existing);
                });

        User user = userRepository.findByKeycloakId(actorUserId).orElseThrow(
                () -> new UserNotFoundException("User with id: " + actorUserId + "not found")
        );

        Instant now = Instant.now();
        Instant blockedUntil = banDuration.isPermanent() ? null : now.plus(banDuration.getDuration());

        UserBan ban = new UserBan();
        ban.setKeycloakUserId(keycloakUserId);
        ban.setBlockedAt(now);
        ban.setPermanent(banDuration.isPermanent());
        ban.setBlockedUntil(blockedUntil);
        ban.setActive(true);
        ban.setReason(reason);
        ban.setActor(user);

        keycloakAdminClient.setUserEnabled(keycloakUserId, false);
        keycloakAdminClient.logoutUser(keycloakUserId);
        userBanRepository.save(ban);
        auditLogService.log(actorUserId, AuditAction.DISABLE_USER, resolveTarget(keycloakUserId),
                buildBanDetails(banDuration, reason));

        sessionRevocationService.markBanned(keycloakUserId, blockedUntil);
        sessionRevocationService.revokeSessionsIssuedBefore(keycloakUserId, now);
    }

    @Transactional
    public void unbanUser(String keycloakUserId, String actorUserId) {
        keycloakAdminClient.setUserEnabled(keycloakUserId, true);

        userBanRepository.findFirstByKeycloakUserIdAndActiveTrueOrderByBlockedAtDesc(keycloakUserId)
                .ifPresent(existing -> {
                    existing.setActive(false);
                    userBanRepository.save(existing);
                });

        sessionRevocationService.clearBan(keycloakUserId);
        auditLogService.log(actorUserId, AuditAction.ENABLE_USER, resolveTarget(keycloakUserId), null);
    }

    private String buildBanDetails(BanDuration banDuration, String reason) {
        String details = "ვადა: " + banDuration.getLabelKa();
        if (reason != null && !reason.isBlank()) {
            details += " · მიზეზი: " + reason.trim();
        }
        return details;
    }

    private String resolveTarget(String keycloakUserId) {
        return userRepository.findByKeycloakId(keycloakUserId)
                .map(User::getEmail)
                .orElse(keycloakUserId);
    }

    @Scheduled(fixedDelay = 300_000L)
    @Transactional
    public void releaseExpiredBans() {
        Instant now = Instant.now();
        List<UserBan> expiredBans = userBanRepository
                .findAllByActiveTrueAndPermanentFalseAndBlockedUntilLessThanEqual(now);

        for (UserBan ban : expiredBans) {
            try {
                keycloakAdminClient.setUserEnabled(ban.getKeycloakUserId(), true);
                ban.setActive(false);
                userBanRepository.save(ban);
                sessionRevocationService.clearBan(ban.getKeycloakUserId());
                log.info("Automatically unbanned Keycloak user {}", ban.getKeycloakUserId());
            } catch (Exception ex) {
                log.error("Failed to automatically unban user {}", ban.getKeycloakUserId(), ex);
            }
        }
    }

    @Transactional(readOnly = true)
    public UserBanResponseDto getBannedUserInfo(String id) {
        Instant  now = Instant.now();
        UserBan userBan = userBanRepository.findActiveBanForUser(id, now)
                .orElseThrow(() -> new UserNotFoundException("User with id: " + id + " is not banned"));
        return UserBanResponseDto.fromEntity(userBan);
    }
}