package chemilabi.trade.notebase_backend.admin.service;

import chemilabi.trade.notebase_backend.admin.dto.AuditLogDto;
import chemilabi.trade.notebase_backend.dto.PageResponse;
import chemilabi.trade.notebase_backend.model.AuditLog;
import chemilabi.trade.notebase_backend.model.User;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import chemilabi.trade.notebase_backend.repository.AuditLogRepository;
import chemilabi.trade.notebase_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private static final int MAX_PAGE_SIZE = 100;

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @Transactional(propagation = Propagation.REQUIRED)
    public void log(String actorId, AuditAction action, String target, String details) {
        User actor = userRepository.getReferenceById(actorId);
        auditLogRepository.save(AuditLog.builder()
                .actor(actor)
                .action(action)
                .target(target)
                .details(details)
                .build());
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditLogDto> getLogs(AuditAction action, String actor, LocalDate from, LocalDate to,
                                             int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt", "id")
        );
        Specification<AuditLog> spec = Specification
                .where(AuditLogSpecifications.withActor())
                .and(AuditLogSpecifications.hasAction(action))
                .and(AuditLogSpecifications.actorMatches(actor))
                .and(AuditLogSpecifications.createdFrom(from != null ? from.atStartOfDay() : null))
                .and(AuditLogSpecifications.createdBefore(to != null ? to.plusDays(1).atStartOfDay() : null));
        return PageResponse.from(auditLogRepository.findAll(spec, pageable).map(AuditLogDto::fromEntity));
    }
}
