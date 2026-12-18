package chemilabi.trade.notebase_backend.service;

import chemilabi.trade.notebase_backend.dto.TagRequestDto;
import chemilabi.trade.notebase_backend.dto.TagResponseDto;
import chemilabi.trade.notebase_backend.exception.ResourceConflictException;
import chemilabi.trade.notebase_backend.exception.ResourceNotFoundException;
import chemilabi.trade.notebase_backend.model.MaterialTag;
import chemilabi.trade.notebase_backend.repository.MaterialTagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TagService {

    private final MaterialTagRepository tagRepository;

    public TagService(MaterialTagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public List<TagResponseDto> getAllTags() {
        return tagRepository.findAllByIsDeletedFalse().stream()
                .map(TagResponseDto::fromEntity)
                .toList();
    }

    @Transactional
    public TagResponseDto createTag(TagRequestDto dto) {
        String name = dto.name().trim();

        Optional<MaterialTag> existing = tagRepository.findByNameIgnoreCase(name);
        if (existing.isPresent()) {
            MaterialTag tag = existing.get();
            if (!tag.isDeleted()) {
                throw new ResourceConflictException("ასეთი თეგი უკვე არსებობს");
            }
            tag.setDeleted(false);
            return TagResponseDto.fromEntity(tagRepository.save(tag));
        }

        MaterialTag tag = new MaterialTag();
        tag.setName(name);
        return TagResponseDto.fromEntity(tagRepository.save(tag));
    }

    @Transactional
    public TagResponseDto renameTag(Long id, TagRequestDto dto) {
        MaterialTag tag = findTag(id);
        String newName = dto.name().trim();

        if (tagRepository.existsByNameIgnoreCaseAndIdNot(newName, id)) {
            throw new ResourceConflictException("ასეთი თეგი უკვე არსებობს");
        }

        tag.setName(newName);
        return TagResponseDto.fromEntity(tagRepository.save(tag));
    }

    @Transactional
    public void deleteTag(Long id) {
        MaterialTag tag = findTag(id);
        tagRepository.deleteMappingsByTagId(id);
        tag.setDeleted(true);
        tagRepository.save(tag);
    }

    private MaterialTag findTag(Long id) {
        return tagRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("თეგი ID-ით " + id + " ვერ მოიძებნა"));
    }
}
