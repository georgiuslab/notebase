package chemilabi.trade.notebase_backend.repository;

import chemilabi.trade.notebase_backend.admin.dto.AdminUserListItemDto;
import chemilabi.trade.notebase_backend.admin.enums.AppRole;
import chemilabi.trade.notebase_backend.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByKeycloakId(String keycloakId);

    @Query(value = """
        SELECT EXISTS(
            SELECT 1
            FROM user_favorite_materials ufm
            JOIN users u ON u.keycloak_id = ufm.user_id
            WHERE u.keycloak_id = :keycloakId
              AND ufm.material_id = :materialId
        )
        """, nativeQuery = true)
    boolean existsFavorite(@Param("keycloakId") String keycloakId, @Param("materialId") Long materialId);

    @Modifying
    @Query(value = """
        DELETE FROM user_favorite_materials ufm
        USING users u
        WHERE ufm.user_id = u.keycloak_id
          AND u.keycloak_id = :keycloakId
          AND ufm.material_id = :materialId
        """, nativeQuery = true)
    int deleteFavorite(@Param("keycloakId") String keycloakId, @Param("materialId") Long materialId);

    @Modifying
    @Query(value = """
        INSERT INTO user_favorite_materials (user_id, material_id)
        SELECT u.keycloak_id, :materialId
        FROM users u
        WHERE u.keycloak_id = :keycloakId
        ON CONFLICT (user_id, material_id) DO NOTHING
        """, nativeQuery = true)
    int insertFavorite(@Param("keycloakId") String keycloakId, @Param("materialId") Long materialId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE User u
            SET u.role = :newRole
            WHERE u.keycloakId = :targetUserId
            """)
    int updateRoleByKeycloakId(
            @Param("targetUserId") String targetUserId,
            @Param("newRole") AppRole newRole
    );

    @Query(value = """
            SELECT new chemilabi.trade.notebase_backend.admin.dto.AdminUserListItemDto(
                u.keycloakId, u.email, u.firstName, u.lastName, u.avatar, u.role, u.createdAt,
                CASE WHEN EXISTS (
                    SELECT 1 FROM UserBan ub
                    WHERE ub.keycloakUserId = u.keycloakId
                      AND ub.active = true
                      AND (ub.permanent = true OR ub.blockedUntil > :now)
                ) THEN true ELSE false END
            )
            FROM User u
            WHERE u.isDeleted = false
              AND (:filterRole = false OR u.role = :role)
              AND (:onlyBanned = false OR EXISTS (
                    SELECT 1 FROM UserBan ub
                    WHERE ub.keycloakUserId = u.keycloakId
                      AND ub.active = true
                      AND (ub.permanent = true OR ub.blockedUntil > :now)))
              AND (:onlyActive = false OR NOT EXISTS (
                    SELECT 1 FROM UserBan ub
                    WHERE ub.keycloakUserId = u.keycloakId
                      AND ub.active = true
                      AND (ub.permanent = true OR ub.blockedUntil > :now)))
              AND (:name = '' OR
                    LOWER(CONCAT(COALESCE(u.firstName, ''), ' ', COALESCE(u.lastName, '')))
                        LIKE LOWER(CONCAT('%', :name, '%')) ESCAPE '\\'
                    OR LOWER(CONCAT(COALESCE(u.lastName, ''), ' ', COALESCE(u.firstName, '')))
                        LIKE LOWER(CONCAT('%', :name, '%')) ESCAPE '\\')
              AND (:email = '' OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%')) ESCAPE '\\')
            """,
            countQuery = """
            SELECT COUNT(u) FROM User u
            WHERE u.isDeleted = false
              AND (:filterRole = false OR u.role = :role)
              AND (:onlyBanned = false OR EXISTS (
                    SELECT 1 FROM UserBan ub
                    WHERE ub.keycloakUserId = u.keycloakId
                      AND ub.active = true
                      AND (ub.permanent = true OR ub.blockedUntil > :now)))
              AND (:onlyActive = false OR NOT EXISTS (
                    SELECT 1 FROM UserBan ub
                    WHERE ub.keycloakUserId = u.keycloakId
                      AND ub.active = true
                      AND (ub.permanent = true OR ub.blockedUntil > :now)))
              AND (:name = '' OR
                    LOWER(CONCAT(COALESCE(u.firstName, ''), ' ', COALESCE(u.lastName, '')))
                        LIKE LOWER(CONCAT('%', :name, '%')) ESCAPE '\\'
                    OR LOWER(CONCAT(COALESCE(u.lastName, ''), ' ', COALESCE(u.firstName, '')))
                        LIKE LOWER(CONCAT('%', :name, '%')) ESCAPE '\\')
              AND (:email = '' OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%')) ESCAPE '\\')
            """)
    Page<AdminUserListItemDto> findAllForAdmin(@Param("now") Instant now,
                                               @Param("filterRole") boolean filterRole,
                                               @Param("role") AppRole role,
                                               @Param("onlyBanned") boolean onlyBanned,
                                               @Param("onlyActive") boolean onlyActive,
                                               @Param("name") String name,
                                               @Param("email") String email,
                                               Pageable pageable);

    @Query("""
        SELECT COUNT(u)
        FROM User u
                WHERE u.isDeleted = false
        """)
    long countUsers();
}