package chemilabi.trade.notebase_backend.repository;

import chemilabi.trade.notebase_backend.model.Report;
import chemilabi.trade.notebase_backend.model.enums.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findAllByMaterial_IdOrderByCreatedAtDesc(Long materialId);
    boolean existsByUser_KeycloakIdAndMaterial_Id(String keycloakId, Long materialId);
    List<Report> findByStatus(ReportStatus status);
}