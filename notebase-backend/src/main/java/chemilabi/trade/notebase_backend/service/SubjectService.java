package chemilabi.trade.notebase_backend.service;

import chemilabi.trade.notebase_backend.admin.service.AuditLogService;
import chemilabi.trade.notebase_backend.dto.PageResponse;
import chemilabi.trade.notebase_backend.dto.SubjectCreateDto;
import chemilabi.trade.notebase_backend.dto.SubjectResponseDto;
import chemilabi.trade.notebase_backend.dto.SubjectUpdateDto;
import chemilabi.trade.notebase_backend.exception.ResourceConflictException;
import chemilabi.trade.notebase_backend.exception.ResourceNotFoundException;
import chemilabi.trade.notebase_backend.model.Faculty;
import chemilabi.trade.notebase_backend.model.Subject;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import chemilabi.trade.notebase_backend.repository.FacultyRepository;
import chemilabi.trade.notebase_backend.repository.SubjectRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SubjectService {

    private static final int MAX_PAGE_SIZE = 100;

    private final SubjectRepository subjectRepository;
    private final FacultyRepository facultyRepository;
    private final AuditLogService auditLogService;

    public SubjectService(SubjectRepository subjectRepository, FacultyRepository facultyRepository,
                          AuditLogService auditLogService) {
        this.subjectRepository = subjectRepository;
        this.facultyRepository = facultyRepository;
        this.auditLogService = auditLogService;
    }

    public List<SubjectResponseDto> getAllSubjects() {
        return subjectRepository.findAllActive().stream()
                .map(SubjectResponseDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<SubjectResponseDto> getSubjectsForAdmin(int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.ASC, "id")
        );
        return PageResponse.from(subjectRepository.findAllActive(pageable).map(SubjectResponseDto::fromEntity));
    }

    @Transactional
    public SubjectResponseDto createSubject(SubjectCreateDto dto, String actorId) {
        String name = dto.name().trim();
        Faculty faculty = getActiveFaculty(dto.facultyId());

        Optional<Subject> existing = subjectRepository.findByNameIgnoreCaseAndFacultyId(name, faculty.getId());
        if (existing.isPresent()) {
            Subject subject = existing.get();
            if (!subject.isDeleted()) {
                throw new ResourceConflictException("ამ ფაკულტეტზე ასეთი საგანი უკვე არსებობს");
            }
            subject.setDeleted(false);
            Subject restored = subjectRepository.save(subject);
            auditLogService.log(actorId, AuditAction.CREATE_SUBJECT, restored.getName(),
                    "ფაკულტეტი: " + faculty.getName() + " · აღდგენილია წაშლილი საგანი");
            return SubjectResponseDto.fromEntity(restored);
        }

        Subject subject = new Subject();
        subject.setName(name);
        subject.setFaculty(faculty);
        Subject saved = subjectRepository.save(subject);
        auditLogService.log(actorId, AuditAction.CREATE_SUBJECT, saved.getName(),
                "ფაკულტეტი: " + faculty.getName());
        return SubjectResponseDto.fromEntity(saved);
    }

    @Transactional
    public SubjectResponseDto updateSubject(Long id, SubjectUpdateDto dto, String actorId) {
        if (dto.name() == null && dto.facultyId() == null) {
            throw new IllegalArgumentException("უნდა გადმოეცეს სახელი ან ფაკულტეტი");
        }

        Subject subject = findSubject(id);

        String newName = dto.name() != null ? dto.name().trim() : subject.getName();
        Faculty newFaculty = dto.facultyId() != null
                ? getActiveFaculty(dto.facultyId())
                : subject.getFaculty();

        if (subjectRepository.existsByNameIgnoreCaseAndFacultyIdAndIdNot(newName, newFaculty.getId(), id)) {
            throw new ResourceConflictException("ამ ფაკულტეტზე ასეთი საგანი უკვე არსებობს");
        }

        String oldName = subject.getName();
        String oldFacultyName = subject.getFaculty().getName();
        boolean nameChanged = !oldName.equals(newName);
        boolean facultyChanged = !subject.getFaculty().getId().equals(newFaculty.getId());

        subject.setName(newName);
        subject.setFaculty(newFaculty);
        Subject saved = subjectRepository.save(subject);

        List<String> changes = new ArrayList<>();
        if (nameChanged) {
            changes.add("სახელი: " + oldName + " → " + newName);
        }
        if (facultyChanged) {
            changes.add("ფაკულტეტი: " + oldFacultyName + " → " + newFaculty.getName());
        }
        auditLogService.log(actorId, AuditAction.UPDATE_SUBJECT, saved.getName(),
                changes.isEmpty() ? null : String.join(" · ", changes));
        return SubjectResponseDto.fromEntity(saved);
    }

    @Transactional
    public void deleteSubject(Long id, String actorId) {
        Subject subject = findSubject(id);
        subject.setDeleted(true);
        subjectRepository.save(subject);
        auditLogService.log(actorId, AuditAction.DELETE_SUBJECT, subject.getName(),
                "ფაკულტეტი: " + subject.getFaculty().getName());
    }

    private Subject findSubject(Long id) {
        return subjectRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("საგანი ID-ით " + id + " ვერ მოიძებნა"));
    }

    private Faculty getActiveFaculty(Long facultyId) {
        return facultyRepository.findByIdAndIsDeletedFalse(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("ფაკულტეტი ID-ით " + facultyId + " ვერ მოიძებნა"));
    }
}
