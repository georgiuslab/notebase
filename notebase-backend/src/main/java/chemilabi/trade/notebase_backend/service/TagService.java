package chemilabi.trade.notebase_backend.service;

import chemilabi.trade.notebase_backend.admin.service.AuditLogService;
import chemilabi.trade.notebase_backend.dto.TagRequestDto;
import chemilabi.trade.notebase_backend.dto.TagResponseDto;
import chemilabi.trade.notebase_backend.exception.ResourceConflictException;
import chemilabi.trade.notebase_backend.exception.ResourceNotFoundException;
import chemilabi.trade.notebase_backend.model.MaterialTag;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import chemilabi.trade.notebase_backend.repository.MaterialTagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TagService {

    private final MaterialTagRepository tagRepository;
    private final AuditLogService auditLogService;

    public TagService(MaterialTagRepository tagRepository, AuditLogService auditLogService) {
        this.tagRepository = tagRepository;
        this.auditLogService = auditLogService;
    }

    public List<TagResponseDto> getAllTags() {
        return tagRepository.findAllByIsDeletedFalseOrderByIdAsc().stream()
                .map(TagResponseDto::fromEntity)
                .toList();
    }

    @Transactional
    public TagResponseDto createTag(TagRequestDto dto, String actorId) {
        String name = dto.name().trim();

        Optional<MaterialTag> existing = tagRepository.findByNameIgnoreCase(name);
        if (existing.isPresent()) {
            MaterialTag tag = existing.get();
            if (!tag.isDeleted()) {
                throw new ResourceConflictException("ასეთი თეგი უკვე არსებობს");
            }
            tag.setDeleted(false);
            MaterialTag restored = tagRepository.save(tag);
            auditLogService.log(actorId, AuditAction.CREATE_TAG, restored.getName(), "აღდგენილია წაშლილი თეგი");
            return TagResponseDto.fromEntity(restored);
        }

        MaterialTag tag = new MaterialTag();
        tag.setName(name);
        MaterialTag saved = tagRepository.save(tag);
        auditLogService.log(actorId, AuditAction.CREATE_TAG, saved.getName(), null);
        return TagResponseDto.fromEntity(saved);
    }

    @Transactional
    public TagResponseDto renameTag(Long id, TagRequestDto dto, String actorId) {
        MaterialTag tag = findTag(id);
        String newName = dto.name().trim();

        if (tagRepository.existsByNameIgnoreCaseAndIdNot(newName, id)) {
            throw new ResourceConflictException("ასეთი თეგი უკვე არსებობს");
        }

        String oldName = tag.getName();
        tag.setName(newName);
        MaterialTag saved = tagRepository.save(tag);
        auditLogService.log(actorId, AuditAction.UPDATE_TAG, saved.getName(), "სახელი: " + oldName + " → " + newName);
        return TagResponseDto.fromEntity(saved);
    }

    @Transactional
    public void deleteTag(Long id, String actorId) {
        MaterialTag tag = findTag(id);
        tag.setDeleted(true);
        tagRepository.save(tag);
        auditLogService.log(actorId, AuditAction.DELETE_TAG, tag.getName(), null);
    }

    private MaterialTag findTag(Long id) {
        return tagRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("თეგი ID-ით " + id + " ვერ მოიძებნა"));
    }
}
