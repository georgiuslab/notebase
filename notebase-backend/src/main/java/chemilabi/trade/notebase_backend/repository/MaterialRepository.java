package chemilabi.trade.notebase_backend.repository;

import chemilabi.trade.notebase_backend.model.Material;
import chemilabi.trade.notebase_backend.model.enums.MaterialStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MaterialRepository extends JpaRepository<Material,Long>, JpaSpecificationExecutor<Material> {

    Optional<Material> findByIdAndIsDeletedFalse(Long id);

    @Modifying(clearAutomatically = true)
    @Query("update Material m set m.likesCount = m.likesCount + 1 where m.id = :id")
    void incrementLikes(@Param("id") Long id);

    @Modifying(clearAutomatically = true)
    @Query("update Material m set m.likesCount = m.likesCount - 1 " +
            "where m.id = :id and m.likesCount > 0")
    void decrementLikes(@Param("id") Long id);

    Optional<Material> findByIdAndIsDeletedFalseAndStatusNot(Long id, MaterialStatus status);

    List<Material> findAllByIsDeletedFalse();

    List<Material> findAllByStatusAndIsDeletedFalse(MaterialStatus status);

    Page<Material> findAllByUploader_KeycloakIdAndIsDeletedFalse(String keycloakId, Pageable pageable);

    Page<Material> findAllByUploader_KeycloakIdAndStatusAndIsDeletedFalse(
            String keycloakId, MaterialStatus status, Pageable pageable);

    @Query("""
        SELECT m.status AS status, COUNT(m) AS count
        FROM Material m
        WHERE m.uploader.keycloakId = :keycloakId
            AND m.isDeleted = false
        GROUP BY m.status
    """)
    List<MaterialStatusCount> countByUploaderKeycloakIdGroupByStatus(@Param("keycloakId") String keycloakId);
    interface MaterialStatusCount {
        MaterialStatus getStatus();
        long getCount();
    }

    @Query("""
        SELECT COUNT(m)
        FROM Material m
        WHERE m.status = :status
            AND m.isDeleted = false
    """)
    long countByStatus(@Param("status") MaterialStatus status);
}
