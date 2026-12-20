package chemilabi.trade.notebase_backend.repository;

import chemilabi.trade.notebase_backend.admin.dto.AdminFacultyListItemDto;
import chemilabi.trade.notebase_backend.model.Faculty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FacultyRepository extends JpaRepository<Faculty,Long> {

    @Query("SELECT f FROM Faculty f LEFT JOIN FETCH f.subjects WHERE f.id = :id")
    Optional<Faculty> findByIdWithSubjects(@Param("id") Long id);

    List<Faculty> findAllByIsDeletedFalseOrderByIdAsc();

    @Query(value = """
            SELECT new chemilabi.trade.notebase_backend.admin.dto.AdminFacultyListItemDto(
                f.id, f.name,
                (SELECT COUNT(s) FROM Subject s WHERE s.faculty = f AND s.isDeleted = false)
            )
            FROM Faculty f
            WHERE f.isDeleted = false
            """,
            countQuery = "SELECT COUNT(f) FROM Faculty f WHERE f.isDeleted = false")
    Page<AdminFacultyListItemDto> findAllForAdmin(Pageable pageable);

    Optional<Faculty> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    Optional<Faculty> findByIdAndIsDeletedFalse(Long id);
}