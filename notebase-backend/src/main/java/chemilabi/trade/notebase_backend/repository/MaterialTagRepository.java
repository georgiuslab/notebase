package chemilabi.trade.notebase_backend.repository;

import chemilabi.trade.notebase_backend.model.MaterialTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface MaterialTagRepository extends JpaRepository<MaterialTag, Long> {

    Set<MaterialTag> findAllByNameInAndIsDeletedFalse(Set<String> names);

    List<MaterialTag> findAllByIsDeletedFalse();

    Optional<MaterialTag> findByIdAndIsDeletedFalse(Long id);

    Optional<MaterialTag> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Modifying
    @Query(value = "DELETE FROM material_tag_mapping WHERE tag_id = :tagId", nativeQuery = true)
    void deleteMappingsByTagId(@Param("tagId") Long tagId);
}
