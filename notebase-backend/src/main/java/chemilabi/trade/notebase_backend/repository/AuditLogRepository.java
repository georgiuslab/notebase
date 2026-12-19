package chemilabi.trade.notebase_backend.repository;

import chemilabi.trade.notebase_backend.admin.dto.AuditLogDto;
import chemilabi.trade.notebase_backend.model.AuditLog;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Query(value = """
            SELECT new chemilabi.trade.notebase_backend.admin.dto.AuditLogDto(
                a.id, a.createdAt, u.email, u.role, a.action, a.target, a.details)
            FROM AuditLog a JOIN a.actor u
            """,
            countQuery = "SELECT COUNT(a) FROM AuditLog a")
    Page<AuditLogDto> findAllForAdmin(Pageable pageable);

    @Query(value = """
            SELECT new chemilabi.trade.notebase_backend.admin.dto.AuditLogDto(
                a.id, a.createdAt, u.email, u.role, a.action, a.target, a.details)
            FROM AuditLog a JOIN a.actor u
            WHERE a.action = :action
            """,
            countQuery = "SELECT COUNT(a) FROM AuditLog a WHERE a.action = :action")
    Page<AuditLogDto> findAllByActionForAdmin(@Param("action") AuditAction action, Pageable pageable);
}
