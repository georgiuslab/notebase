package chemilabi.trade.notebase_backend.admin.model;

import chemilabi.trade.notebase_backend.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "user_bans")
@Getter
@Setter
public class UserBan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "keycloak_user_id", nullable = false)
    private String keycloakUserId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor", nullable = false)
    private User actor;

    @Column(name = "blocked_at", nullable = false)
    private Instant blockedAt;

    @Column(name = "blocked_until")
    private Instant blockedUntil;

    @Column(name = "permanent", nullable = false)
    private boolean permanent;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "reason", length = 500)
    private String reason;
}