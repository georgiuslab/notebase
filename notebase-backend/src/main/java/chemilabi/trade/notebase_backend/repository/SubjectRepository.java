package chemilabi.trade.notebase_backend.repository;

import chemilabi.trade.notebase_backend.model.Faculty;
import chemilabi.trade.notebase_backend.model.Subject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject,Long> {

    @Query("SELECT s FROM Subject s JOIN FETCH s.faculty f WHERE s.isDeleted = false AND f.isDeleted = false ORDER BY s.id ASC")
    List<Subject> findAllActive();

    @Query(value = "SELECT s FROM Subject s JOIN FETCH s.faculty f WHERE s.isDeleted = false AND f.isDeleted = false",
            countQuery = "SELECT COUNT(s) FROM Subject s WHERE s.isDeleted = false AND s.faculty.isDeleted = false")
    Page<Subject> findAllActive(Pageable pageable);

    @Query("SELECT s FROM Subject s JOIN FETCH s.faculty f WHERE s.id = :id AND s.isDeleted = false AND f.isDeleted = false")
    Optional<Subject> findActiveById(@Param("id") Long id);

    Optional<Subject> findByIdAndIsDeletedFalse(Long id);

    Optional<Subject> findByNameIgnoreCaseAndFacultyId(String name, Long facultyId);

    boolean existsByNameIgnoreCaseAndFacultyIdAndIdNot(String name, Long facultyId, Long id);

    @Query("SELECT s.faculty FROM Subject s WHERE s.id = :id")
    Optional<Faculty> findFacultyBySubjectId(@Param("id") Long id);
}
