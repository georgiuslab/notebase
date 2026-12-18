package chemilabi.trade.notebase_backend.model;

import chemilabi.trade.notebase_backend.admin.enums.AppRole;
import chemilabi.trade.notebase_backend.admin.model.UserBan;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @Column(name = "keycloak_id", nullable = false, unique = true)
    private String keycloakId;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 50)
    private AppRole role;

    @Builder.Default
    @Column(name = "is_deleted",  nullable = false)
    private boolean isDeleted = false;

    @Column(name = "avatar")
    private String avatar;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private OffsetDateTime createdAt;

    @Builder.Default
    @OneToMany(mappedBy = "actor")
    private Set<AuditLog> auditLogs = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Like> likes = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "uploader")
    private Set<Material> materials = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "user")
    private Set<Report> reports = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "actor")
    private Set<UserBan> userBans = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "user_favorite_materials",
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "keycloak_id"),
            inverseJoinColumns = @JoinColumn(name = "material_id")
    )
    @Builder.Default
    private Set<Material> favorites = new HashSet<>();

    public void anonymize() {
        UUID uuid = UUID.randomUUID();
        this.firstName = null;
        this.lastName = null;
        this.email = "deleted-" + uuid + "@deleted.local";
        this.avatar = "defaults/deletedUser.png";
        this.favorites.clear();
        this.likes.clear();
        this.isDeleted = true;
    }
}