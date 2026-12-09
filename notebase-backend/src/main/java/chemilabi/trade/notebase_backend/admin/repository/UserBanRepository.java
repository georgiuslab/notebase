package chemilabi.trade.notebase_backend.admin.repository;

import chemilabi.trade.notebase_backend.admin.model.UserBan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserBanRepository extends JpaRepository<UserBan, Long> {

    Optional<UserBan> findFirstByKeycloakUserIdAndActiveTrueOrderByBlockedAtDesc(String keycloakUserId);

    List<UserBan> findAllByActiveTrueAndPermanentFalseAndBlockedUntilLessThanEqual(Instant now);
}
