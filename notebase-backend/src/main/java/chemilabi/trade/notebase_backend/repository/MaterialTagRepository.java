package chemilabi.trade.notebase_backend.repository;

import chemilabi.trade.notebase_backend.model.MaterialTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface MaterialTagRepository extends JpaRepository<MaterialTag, Long> {

    Set<MaterialTag> findAllByNameInAndIsDeletedFalse(Set<String> names);

    List<MaterialTag> findAllByIsDeletedFalseOrderByIdAsc();

    Optional<MaterialTag> findByIdAndIsDeletedFalse(Long id);

    Optional<MaterialTag> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
