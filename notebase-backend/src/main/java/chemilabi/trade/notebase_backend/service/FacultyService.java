package chemilabi.trade.notebase_backend.service;

import chemilabi.trade.notebase_backend.admin.dto.AdminFacultyListItemDto;
import chemilabi.trade.notebase_backend.admin.service.AuditLogService;
import chemilabi.trade.notebase_backend.dto.FacultyCreateDto;
import chemilabi.trade.notebase_backend.dto.FacultyResponseDto;
import chemilabi.trade.notebase_backend.dto.FacultyUpdateDto;
import chemilabi.trade.notebase_backend.dto.PageResponse;
import chemilabi.trade.notebase_backend.dto.SubjectResponseDto;
import chemilabi.trade.notebase_backend.exception.ResourceConflictException;
import chemilabi.trade.notebase_backend.exception.ResourceNotFoundException;
import chemilabi.trade.notebase_backend.model.Faculty;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import chemilabi.trade.notebase_backend.repository.FacultyRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class FacultyService {

    private static final int MAX_PAGE_SIZE = 100;

    private final FacultyRepository facultyRepository;
    private final AuditLogService auditLogService;

    public FacultyService(FacultyRepository facultyRepository, AuditLogService auditLogService) {
        this.facultyRepository = facultyRepository;
        this.auditLogService = auditLogService;
    }

    public List<FacultyResponseDto> getAllFaculties() {
        return facultyRepository.findAllByIsDeletedFalseOrderByIdAsc().stream()
                .map(FacultyResponseDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminFacultyListItemDto> getFacultiesForAdmin(int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.ASC, "id")
        );
        return PageResponse.from(facultyRepository.findAllForAdmin(pageable));
    }

    @Transactional
    public FacultyResponseDto createFaculty(FacultyCreateDto dto, String actorId) {
        if (dto.name() == null || dto.name().isBlank()) {
            throw new IllegalArgumentException("ფაკულტეტის სახელი არ უნდა იყოს ცარიელი");
        }

        Optional<Faculty> existingFaculty = facultyRepository.findByNameIgnoreCase(dto.name().trim());

        if (existingFaculty.isPresent()) {
            Faculty faculty = existingFaculty.get();
            if (faculty.isDeleted()) {
                faculty.setDeleted(false);
                Faculty restored = facultyRepository.save(faculty);
                auditLogService.log(actorId, AuditAction.CREATE_FACULTY, restored.getName(), "აღდგენილია წაშლილი ფაკულტეტი");
                return FacultyResponseDto.fromEntity(restored);
            } else {
                throw new IllegalArgumentException("ასეთი ფაკულტეტი უკვე არსებობს");
            }
        }

        Faculty newFaculty = new Faculty();
        newFaculty.setName(dto.name().trim());
        newFaculty.setDeleted(false);

        Faculty savedFaculty = facultyRepository.save(newFaculty);
        auditLogService.log(actorId, AuditAction.CREATE_FACULTY, savedFaculty.getName(), null);
        return FacultyResponseDto.fromEntity(savedFaculty);
    }

    @Transactional
    public FacultyResponseDto updateFaculty(Long id, FacultyUpdateDto dto, String actorId) {
        Faculty faculty = facultyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("ფაკულტეტი ID-ით " + id + " ვერ მოიძებნა"));

        String newName = dto.name().trim();
        if (facultyRepository.existsByNameIgnoreCaseAndIdNot(newName, id)) {
            throw new ResourceConflictException("ასეთი სახელის ფაკულტეტი უკვე არსებობს");
        }

        String oldName = faculty.getName();
        faculty.setName(newName);
        Faculty saved = facultyRepository.save(faculty);
        auditLogService.log(actorId, AuditAction.UPDATE_FACULTY, saved.getName(), "სახელი: " + oldName + " → " + newName);
        return FacultyResponseDto.fromEntity(saved);
    }

    @Transactional
    public void deleteFaculty(Long id, String actorId) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ფაკულტეტი ID-ით " + id + " ვერ მოიძებნა"));

        if (faculty.isDeleted()) {
            throw new ResourceNotFoundException("ფაკულტეტი უკვე წაშლილია");
        }

        faculty.setDeleted(true);
        facultyRepository.save(faculty);
        auditLogService.log(actorId, AuditAction.DELETE_FACULTY, faculty.getName(), null);
    }

    @Transactional(readOnly = true)
    public List<SubjectResponseDto> getSubjectsByFacultyId(Long facultyId) {
        Faculty faculty = facultyRepository.findByIdWithSubjects(facultyId)
                .filter(f -> !f.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("ფაკულტეტი აიდით " +  facultyId + " ვერ მოიძებნა"));
        return faculty.getSubjects().stream()
                .filter(subject -> !subject.isDeleted())
                .map(SubjectResponseDto::fromEntity)
                .toList();
    }
}