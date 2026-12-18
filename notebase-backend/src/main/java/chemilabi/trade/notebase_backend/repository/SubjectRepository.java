package chemilabi.trade.notebase_backend.repository;

import chemilabi.trade.notebase_backend.model.Faculty;
import chemilabi.trade.notebase_backend.model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject,Long> {
    List<Subject> findAllByIsDeletedFalse();

    Optional<Subject> findByIdAndIsDeletedFalse(Long id);

    // წაშლილსაც ითვლის, რომ POST-ზე შეგვეძლოს აღდგენა
    Optional<Subject> findByNameIgnoreCaseAndFacultyId(String name, Long facultyId);

    // უნიკალურობის შემოწმება რედაქტირებისას (წაშლილებიც ითვლება)
    boolean existsByNameIgnoreCaseAndFacultyIdAndIdNot(String name, Long facultyId, Long id);

    @Query("SELECT s.faculty FROM Subject s WHERE s.id = :id")
    Optional<Faculty> findFacultyBySubjectId(@Param("id") Long id);
}
