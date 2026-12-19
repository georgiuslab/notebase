package chemilabi.trade.notebase_backend.repository;

import chemilabi.trade.notebase_backend.model.AuditLog;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Query(value = "SELECT a FROM AuditLog a JOIN FETCH a.actor",
            countQuery = "SELECT COUNT(a) FROM AuditLog a")
    Page<AuditLog> findAllForAdmin(Pageable pageable);

    @Query(value = "SELECT a FROM AuditLog a JOIN FETCH a.actor WHERE a.action = :action",
            countQuery = "SELECT COUNT(a) FROM AuditLog a WHERE a.action = :action")
    Page<AuditLog> findAllByActionForAdmin(@Param("action") AuditAction action, Pageable pageable);
}
