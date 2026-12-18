package chemilabi.trade.notebase_backend.service;

import chemilabi.trade.notebase_backend.dto.SubjectCreateDto;
import chemilabi.trade.notebase_backend.dto.SubjectResponseDto;
import chemilabi.trade.notebase_backend.dto.SubjectUpdateDto;
import chemilabi.trade.notebase_backend.exception.ResourceConflictException;
import chemilabi.trade.notebase_backend.exception.ResourceNotFoundException;
import chemilabi.trade.notebase_backend.model.Faculty;
import chemilabi.trade.notebase_backend.model.Subject;
import chemilabi.trade.notebase_backend.repository.FacultyRepository;
import chemilabi.trade.notebase_backend.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final FacultyRepository facultyRepository;

    public SubjectService(SubjectRepository subjectRepository, FacultyRepository facultyRepository) {
        this.subjectRepository = subjectRepository;
        this.facultyRepository = facultyRepository;
    }

    public List<SubjectResponseDto> getAllSubjects() {
        return subjectRepository.findAllByIsDeletedFalse().stream()
                .map(SubjectResponseDto::fromEntity)
                .toList();
    }

    @Transactional
    public SubjectResponseDto createSubject(SubjectCreateDto dto) {
        String name = dto.name().trim();
        Faculty faculty = getActiveFaculty(dto.facultyId());

        Optional<Subject> existing = subjectRepository.findByNameIgnoreCaseAndFacultyId(name, faculty.getId());
        if (existing.isPresent()) {
            Subject subject = existing.get();
            if (!subject.isDeleted()) {
                throw new ResourceConflictException("ამ ფაკულტეტზე ასეთი საგანი უკვე არსებობს");
            }
            subject.setDeleted(false);
            return SubjectResponseDto.fromEntity(subjectRepository.save(subject));
        }

        Subject subject = new Subject();
        subject.setName(name);
        subject.setFaculty(faculty);
        return SubjectResponseDto.fromEntity(subjectRepository.save(subject));
    }

    @Transactional
    public SubjectResponseDto updateSubject(Long id, SubjectUpdateDto dto) {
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

        subject.setName(newName);
        subject.setFaculty(newFaculty);
        return SubjectResponseDto.fromEntity(subjectRepository.save(subject));
    }

    @Transactional
    public void deleteSubject(Long id) {
        Subject subject = findSubject(id);
        subject.setDeleted(true);
        subjectRepository.save(subject);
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
