package chemilabi.trade.notebase_backend.admin.repository;

import chemilabi.trade.notebase_backend.admin.model.UserBan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserBanRepository extends JpaRepository<UserBan, Long> {

    Optional<UserBan> findFirstByKeycloakUserIdAndActiveTrueOrderByBlockedAtDesc(String keycloakUserId);

    List<UserBan> findAllByActiveTrueAndPermanentFalseAndBlockedUntilLessThanEqual(Instant now);

    @Query("""
            SELECT ub FROM UserBan ub
            WHERE ub.keycloakUserId = :keycloakUserId
              AND ub.active = true
              AND (ub.permanent = true OR ub.blockedUntil > :now)
            ORDER BY ub.blockedAt DESC
            """)
    Optional<UserBan> findActiveBanForUser(
            @Param("keycloakUserId") String keycloakUserId,
            @Param("now") Instant now
    );
}
