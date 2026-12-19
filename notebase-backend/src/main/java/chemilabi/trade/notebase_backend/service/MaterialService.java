package chemilabi.trade.notebase_backend.service;

import chemilabi.trade.notebase_backend.admin.service.AuditLogService;
import chemilabi.trade.notebase_backend.aws.S3Service;
import chemilabi.trade.notebase_backend.dto.*;
import chemilabi.trade.notebase_backend.exception.ResourceNotFoundException;
import chemilabi.trade.notebase_backend.exception.UserNotFoundException;
import chemilabi.trade.notebase_backend.model.*;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import chemilabi.trade.notebase_backend.model.enums.MaterialStatus;
import chemilabi.trade.notebase_backend.moderator.dto.*;
import chemilabi.trade.notebase_backend.model.enums.SortOption;
import chemilabi.trade.notebase_backend.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class MaterialService {
    private final MaterialRepository materialRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;
    private final MaterialTagRepository materialTagRepository;
    private final S3Service s3Service;
    private final LikeRepository likeRepository;
    private final ReportRepository reportRepository;
    private final AuditLogService auditLogService;

    @Transactional
    public MaterialResponseDto saveMaterial(JwtAuthenticationToken token, MaterialCreateDto dto) {
        String keycloakId = token.getToken().getSubject();

        User uploader = userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + keycloakId + " not found"));

        Subject subject = subjectRepository.findActiveById(dto.subjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject with ID " + dto.subjectId() + " not found"));

        String avatar = s3Service.generatePresignedDownloadUrl(uploader.getAvatar());

        Set<MaterialTag> managedTags = new HashSet<>();
        if (dto.tagNames() != null && !dto.tagNames().isEmpty()) {
            managedTags = materialTagRepository.findAllByNameInAndIsDeletedFalse(dto.tagNames());
        }

        Material material = Material.builder()
                .title(dto.title())
                .description(dto.description())
                .fileUrl(dto.fileKey())
                .status(MaterialStatus.PENDING)
                .uploader(uploader)
                .subject(subject)
                .tags(managedTags)
                .isDeleted(false)
                .build();

        Material savedMaterial = materialRepository.save(material);
        auditLogService.log(keycloakId, AuditAction.UPLOAD_MATERIAL, savedMaterial.getTitle(), null);

        return MaterialResponseDto.fromEntity(savedMaterial, false, false, false, avatar);
    }

    @Transactional(readOnly = true)
    public List<MaterialResponseDto> getAllMaterials(String keycloakId) {
        List<Material> allMaterials = materialRepository.findAllByIsDeletedFalse();
        if (allMaterials.isEmpty()) {
            throw new ResourceNotFoundException("No material found");
        }

        return allMaterials.stream()
                .map(material -> toMaterialResponseDto(material, keycloakId))
                .toList();
    }

    @Transactional
    public void deleteMaterial(Long materialId, JwtAuthenticationToken token) {
        String currentUserId = token.getToken().getSubject();

        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new ResourceNotFoundException("Material with ID " + materialId + " not found"));

        if (material.isDeleted()) {
            throw new ResourceNotFoundException("Material with ID " + materialId + " is already deleted");
        }

        boolean isOwner = material.getUploader() != null
                && Objects.equals(currentUserId, material.getUploader().getKeycloakId());

        boolean isPrivileged = hasAnyRole(token);

        if (!isOwner && !isPrivileged) {
            throw new AccessDeniedException("You do not have permission to delete this material");
        }

        material.setDeleted(true);
        materialRepository.save(material);
        auditLogService.log(currentUserId, AuditAction.DELETE_MATERIAL, material.getTitle(), null);
    }

    @Transactional(readOnly = true)
    public PageResponse<MaterialResponseDto> search(String q, List<String> tags,
                                                    SortOption sort, int page, int size,
                                                    String keycloakId) {
        Pageable pageable = PageRequest.of(page, size, sort.toSort());

        Specification<Material> spec = MaterialSpecifications.isNotDeleted()
                .and(MaterialSpecifications.isApproved())
                .and(MaterialSpecifications.matchesText(q))
                .and(MaterialSpecifications.hasAnyTag(tags));

        Page<MaterialResponseDto> result = materialRepository
                .findAll(spec, pageable)
                .map(material -> toMaterialResponseDto(material, keycloakId));

        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public List<MaterialResponseDto> getFavoriteMaterials(String userId) {
        User user = userRepository.findByKeycloakId(userId)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + userId + " not found"));

        return user.getFavorites().stream()
                .filter(material -> !material.isDeleted())
                .map(material -> toMaterialResponseDto(material, userId))
                .toList();
    }

    @Transactional(readOnly = true)
    public MaterialResponseDto getMaterial(Long id, String keycloakId) {
        Material material = materialRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Material with ID " + id + " not found"));

        boolean isOwner = keycloakId != null
                && material.getUploader() != null
                && keycloakId.equals(material.getUploader().getKeycloakId());

        boolean isApproved = material.getStatus() == MaterialStatus.APPROVED;

        if (!isApproved && !isOwner) {
            throw new ResourceNotFoundException(
                    "Material with ID " + id + " not found or is awaiting approval");
        }

        String downloadUrl = s3Service.generatePresignedDownloadUrl(material.getFileUrl());

        String avatar = s3Service.generatePresignedDownloadUrl(material.getUploader().getAvatar());

        boolean isLiked = keycloakId != null &&
                likeRepository.existsByUser_KeycloakIdAndMaterial_Id(keycloakId, id);
        boolean isFavorite = keycloakId != null &&
                userRepository.existsFavorite(keycloakId, material.getId());
        boolean isReportedByMe = reportRepository
                .existsByUser_KeycloakIdAndMaterial_Id(keycloakId, material.getId());

        Set<String> tagNames = material.activeTagNames();

        return new MaterialResponseDto(
                material.getId(),
                material.getTitle(),
                material.getDescription(),
                downloadUrl,
                material.getStatus().name(),
                UserSummaryDto.fromEntity(material.getUploader(), avatar),
                material.getSubject().getName(),
                material.getLikesCount(),
                isLiked,
                isFavorite,
                isReportedByMe,
                tagNames,
                material.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<MyUploadsResponseDto> getMyUploads(String keycloakId, MaterialStatus status, Pageable pageable) {
        Page<Material> materialsPage = (status == null)
                ? materialRepository.findAllByUploader_KeycloakIdAndIsDeletedFalse(keycloakId, pageable)
                : materialRepository.findAllByUploader_KeycloakIdAndStatusAndIsDeletedFalse(keycloakId, status, pageable);

        Page<MyUploadsResponseDto> mappedPage = materialsPage.map(material -> {
            boolean isLiked = likeRepository.existsByUser_KeycloakIdAndMaterial_Id(keycloakId, material.getId());
            boolean isFavorite = userRepository.existsFavorite(keycloakId, material.getId());
            String avatar = s3Service.generatePresignedDownloadUrl(material.getUploader().getAvatar());
            return MyUploadsResponseDto.fromEntity(
                    material,
                    isLiked,
                    isFavorite,
                    avatar
            );
        });
        return PageResponse.from(mappedPage);
    }

    @Transactional(readOnly = true)
    public MyUploadsStatsDto getMyUploadsStats(String keycloakId) {
        Map<MaterialStatus, Long> counts = materialRepository
                .countByUploaderKeycloakIdGroupByStatus(keycloakId)
                .stream()
                .collect(Collectors.toMap(MaterialRepository.MaterialStatusCount::getStatus, MaterialRepository.MaterialStatusCount::getCount));

        long approved = counts.getOrDefault(MaterialStatus.APPROVED, 0L);
        long pending = counts.getOrDefault(MaterialStatus.PENDING, 0L);
        long rejected = counts.getOrDefault(MaterialStatus.REJECTED, 0L);
        long total = approved + pending + rejected;

        return new MyUploadsStatsDto(total, approved, pending, rejected);
    }

    @Transactional
    public void approveMaterial(Long materialId, String moderatorId) {
        Material material = materialRepository.findById(materialId)
                .filter(m -> !m.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Material with ID " + materialId + " not found"));

        if (material.getStatus() != MaterialStatus.PENDING) {
            throw new IllegalArgumentException("Material with ID " + materialId + " has already been reviewed");
        }

        User user = userRepository.findByKeycloakId(moderatorId)
                        .orElseThrow(() -> new ResourceNotFoundException("User with ID " + moderatorId + " not found"));

        material.setStatus(MaterialStatus.APPROVED);
        material.setReviewedBy(user);
        material.setReviewedAt(LocalDateTime.now());
        auditLogService.log(moderatorId, AuditAction.APPROVE_MATERIAL, material.getTitle(), null);
    }

    @Transactional
    public void rejectMaterial(Long materialId, String moderatorId, RejectMaterialRequest request) {
        Material material = materialRepository.findById(materialId)
                .filter(m -> !m.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Material with ID " + materialId + " not found"));

        if (material.getStatus() != MaterialStatus.PENDING) {
            throw new IllegalArgumentException("Material with ID " + materialId + " has already been reviewed");
        }

        User user = userRepository.findByKeycloakId(moderatorId)
                        .orElseThrow(() -> new ResourceNotFoundException("User with ID " + moderatorId + " not found"));

        material.setStatus(MaterialStatus.REJECTED);
        material.setReviewedBy(user);
        material.setReviewedAt(LocalDateTime.now());
        material.setRejectionReason(request.reason());
        material.setRejectionComment(request.comment());
        auditLogService.log(moderatorId, AuditAction.REJECT_MATERIAL, material.getTitle(),
                "მიზეზი: " + request.reason().getLabelKa());
    }

    @Transactional(readOnly = true)
    public List<PendingMaterialsDto> getPendingMaterials(String keycloakId) {
        List<Material> pendingMaterials = materialRepository
                .findAllByStatusAndIsDeletedFalse(MaterialStatus.PENDING);

        return pendingMaterials.stream()
                .map(material -> {

                    String avatarKey = material.getUploader().getAvatar();
                    String avatar = (avatarKey != null && !avatarKey.isBlank())
                            ? s3Service.generatePresignedDownloadUrl(avatarKey)
                            : null;

                    FileMeta fileMeta = s3Service.getFileMeta(material.getFileUrl());

                    return new PendingMaterialsDto(
                            material.getId(),
                            material.getTitle(),
                            material.getStatus().name(),
                            UserSummaryDto.fromEntity(material.getUploader(), avatar),
                            material.getSubject().getName(),
                            material.getCreatedAt(),
                            fileMeta
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public ModerationMaterialDetailDto getPendingMaterialById(Long id, String keycloakId) {
        Material material = materialRepository.findById(id)
                .filter(m -> !m.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Material with ID " + id + " not found"));

        if (material.getStatus() != MaterialStatus.PENDING) {
            throw new ResourceNotFoundException("Pending material with ID " + id + " not found");
        }

        String avatarKey = material.getUploader().getAvatar();
        String avatar = (avatarKey != null && !avatarKey.isBlank())
                ? s3Service.generatePresignedDownloadUrl(avatarKey)
                : null;

        User user = material.getUploader();

        String downloadUrl = (material.getFileUrl() != null && !material.getFileUrl().isBlank())
                ? s3Service.generatePresignedDownloadUrl(material.getFileUrl())
                : null;

        Faculty faculty = subjectRepository.findFacultyBySubjectId(material.getSubject().getId())
                .orElseThrow(() -> new ResourceNotFoundException
                        ("Faculty with ID " + material.getSubject().getId() + " not found"));

        Set<String> tags = material.activeTagNames();

        return new ModerationMaterialDetailDto(
                material.getId(),
                material.getTitle(),
                material.getDescription(),
                material.getStatus().name(),
                UserSummaryDto.fromEntity(user, avatar),
                material.getSubject().getName(),
                faculty.getName(),
                tags,
                material.getCreatedAt(),
                downloadUrl
        );
    }

    @Transactional
    public void reportMaterial(@NotNull Long id, @Valid ReportRequestDto reportRequest, String keycloakId) {
        Report report =  new Report();
        Material material = materialRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Material with ID " + id + " not found"));
        User user = userRepository.findByKeycloakId(keycloakId).orElseThrow(
                () -> new UserNotFoundException("User with ID " + keycloakId + " not found")
        );
        report.setMaterial(material);
        report.setUser(user);
        report.setReason(reportRequest.reportReason());
        report.setDetails(reportRequest.details());

        reportRepository.save(report);
        auditLogService.log(keycloakId, AuditAction.REPORT_MATERIAL, material.getTitle(),
                "მიზეზი: " + reportRequest.reportReason().getLabelKa());
    }

    //HELPER METHODS//
    //------------------------------------------------------------------------------------------------//
    private MaterialResponseDto toMaterialResponseDto(Material material, String keycloakId) {
        boolean isLiked = keycloakId != null &&
                likeRepository.existsByUser_KeycloakIdAndMaterial_Id(keycloakId, material.getId());
        boolean isFavorite = keycloakId != null &&
                userRepository.existsFavorite(keycloakId, material.getId());
        boolean isReportedByMe = reportRepository
                .existsByUser_KeycloakIdAndMaterial_Id(keycloakId, material.getId());
        String avatar = s3Service.generatePresignedDownloadUrl(material.getUploader().getAvatar());
        return MaterialResponseDto.fromEntity(material, isLiked, isFavorite, isReportedByMe, avatar);
    }

    private boolean hasAnyRole(JwtAuthenticationToken token) {
        if (token == null) {
            return false;
        }
        Set<String> allowedRoles = Set.of(new String[]{"ADMIN", "MODERATOR"});
        return token.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(allowedRoles::contains);
    }
///////////////////////////////////////////////////////////////////////////////////////////
    @Transactional(readOnly = true)
    public ReportedMaterialDetailDto getReportedMaterialById(Long id) {
        Material material = materialRepository.findById(id)
                .filter(m -> !m.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Material with ID " + id + " not found"));

        List<Report> materialReports = reportRepository.findAllByMaterial_IdOrderByCreatedAtDesc(id);
        if (materialReports.isEmpty()) {
            throw new ResourceNotFoundException("No reports found for material with ID " + id);
        }

        Faculty faculty = subjectRepository.findFacultyBySubjectId(material.getSubject().getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Faculty with ID " + material.getSubject().getId() + " not found"));

        Set<String> tags = material.activeTagNames();

        String uploaderAvatarKey = material.getUploader().getAvatar();
        String uploaderAvatar = (uploaderAvatarKey != null && !uploaderAvatarKey.isBlank())
                ? s3Service.generatePresignedDownloadUrl(uploaderAvatarKey)
                : null;

        String downloadUrl = (material.getFileUrl() != null && !material.getFileUrl().isBlank())
                ? s3Service.generatePresignedDownloadUrl(material.getFileUrl())
                : null;

        List<ReportSummaryDto> reportDtos = materialReports.stream()
                .map(report -> {
                    String reporterAvatarKey = report.getUser().getAvatar();
                    String reporterAvatar = (reporterAvatarKey != null && !reporterAvatarKey.isBlank())
                            ? s3Service.generatePresignedDownloadUrl(reporterAvatarKey)
                            : null;
                    return ReportSummaryDto.fromEntity(report, reporterAvatar);
                })
                .toList();

        return new ReportedMaterialDetailDto(
                material.getId(),
                material.getTitle(),
                material.getDescription(),
                material.getStatus().name(),
                UserSummaryDto.fromEntity(material.getUploader(), uploaderAvatar),
                material.getSubject().getName(),
                faculty.getName(),
                tags,
                material.getCreatedAt(),
                downloadUrl,
                reportDtos.size(),
                reportDtos
        );
    }
}