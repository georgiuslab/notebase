package chemilabi.trade.notebase_backend.admin.service;

import chemilabi.trade.notebase_backend.model.AuditLog;
import chemilabi.trade.notebase_backend.model.User;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public final class AuditLogSpecifications {

    private AuditLogSpecifications() {}

    private static Specification<AuditLog> noFilter() {
        return (root, query, cb) -> cb.conjunction();
    }

    public static Specification<AuditLog> withActor() {
        return (root, query, cb) -> {
            Class<?> resultType = query.getResultType();
            if (!Long.class.equals(resultType) && !long.class.equals(resultType)) {
                root.fetch("actor");
            }
            return cb.conjunction();
        };
    }

    public static Specification<AuditLog> hasAction(AuditAction action) {
        if (action == null) return noFilter();
        return (root, query, cb) -> cb.equal(root.get("action"), action);
    }

    public static Specification<AuditLog> createdFrom(LocalDateTime from) {
        if (from == null) return noFilter();
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<AuditLog> createdBefore(LocalDateTime before) {
        if (before == null) return noFilter();
        return (root, query, cb) -> cb.lessThan(root.get("createdAt"), before);
    }

    public static Specification<AuditLog> actorMatches(String text) {
        if (text == null || text.isBlank()) return noFilter();
        String pattern = "%" + escapeLike(text.trim().replaceAll("\\s+", " ").toLowerCase()) + "%";
        return (root, query, cb) -> {
            Join<AuditLog, User> actor = root.join("actor");
            Expression<String> first = cb.lower(cb.coalesce(actor.<String>get("firstName"), ""));
            Expression<String> last = cb.lower(cb.coalesce(actor.<String>get("lastName"), ""));
            return cb.or(
                    cb.like(cb.lower(actor.get("email")), pattern, '\\'),
                    cb.like(cb.concat(cb.concat(first, " "), last), pattern, '\\'),
                    cb.like(cb.concat(cb.concat(last, " "), first), pattern, '\\'));
        };
    }

    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
