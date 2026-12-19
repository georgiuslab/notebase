package chemilabi.trade.notebase_backend.service;

import chemilabi.trade.notebase_backend.admin.service.AuditLogService;
import chemilabi.trade.notebase_backend.exception.ResourceNotFoundException;
import chemilabi.trade.notebase_backend.model.Material;
import chemilabi.trade.notebase_backend.model.Report;
import chemilabi.trade.notebase_backend.model.User;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import chemilabi.trade.notebase_backend.model.enums.ReportStatus;
import chemilabi.trade.notebase_backend.moderator.dto.ReportListDto;
import chemilabi.trade.notebase_backend.repository.MaterialRepository;
import chemilabi.trade.notebase_backend.repository.ReportRepository;
import chemilabi.trade.notebase_backend.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ReportService {
    private ReportRepository reportRepository;
    private UserRepository userRepository;
    private MaterialRepository materialRepository;
    private AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public List<ReportListDto> getPendingReports() {
        List<Report> reports = reportRepository.findByStatus(ReportStatus.PENDING);
        if (reports.isEmpty()) {
            throw new ResourceNotFoundException("Pending reports not found");
        }

        return reports.stream()
                .map(ReportListDto::fromEntity)
                .toList();
    }

    @Transactional
    public void rejectReport(Long id, String keycloakId) {
        Report report = reportRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Report not found"));
        if(report.getStatus() != ReportStatus.PENDING){
            throw new IllegalArgumentException("Report with id: " + id + "has already been reviewed");
        }
        User user = userRepository.findByKeycloakId(keycloakId)
                        .orElseThrow(()->new ResourceNotFoundException("User with id: " + keycloakId + "not found"));
        report.setStatus(ReportStatus.REJECTED);
        report.setReviewedBy(user);
        report.setReviewedAt(LocalDateTime.now());
        auditLogService.log(keycloakId, AuditAction.REJECT_REPORT, report.getMaterial().getTitle(),
                "მიზეზი: " + report.getReason().getLabelKa());
    }

    @Transactional
    public Void approveReport(Long id, String keycloakId) {
        Report report = reportRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Report not found"));
        if(report.getStatus() != ReportStatus.PENDING){
            throw new IllegalArgumentException("Report with id: " + id + "has already been reviewed");
        }
        User user = userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(()->new ResourceNotFoundException("User with id: " + keycloakId + "not found"));

        Material material = materialRepository.findById(report.getMaterial().getId())
                        .orElseThrow(
                                ()->new ResourceNotFoundException("Material with id: "
                                        + report.getMaterial().getId() + "not found")
                        );
        material.setDeleted(true);
        report.setStatus(ReportStatus.RESOLVED);
        report.setReviewedBy(user);
        report.setReviewedAt(LocalDateTime.now());
        materialRepository.save(material);
        reportRepository.save(report);
        auditLogService.log(keycloakId, AuditAction.APPROVE_REPORT, material.getTitle(),
                "მიზეზი: " + report.getReason().getLabelKa() + " · მასალა წაიშალა");
        return null;
    }
}
