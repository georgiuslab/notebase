package chemilabi.trade.notebase_backend.admin.controller;

import chemilabi.trade.notebase_backend.dto.TagRequestDto;
import chemilabi.trade.notebase_backend.dto.TagResponseDto;
import chemilabi.trade.notebase_backend.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/tags")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminTagController {

    private final TagService tagService;

    @Operation(summary = "ახალი თეგის დამატება", description = "სახელი უნიკალური უნდა იყოს " +
            "(თუ ლათინურად შეიყვანთ, დიდ და პატარა ასოებს შორის სხვაობა არაა")
    @PostMapping
    public ResponseEntity<TagResponseDto> createTag(@Valid @RequestBody TagRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tagService.createTag(dto));
    }

    @Operation(summary = "თეგის სახელის შეცვლა")
    @PutMapping("/{id}")
    public ResponseEntity<TagResponseDto> renameTag(@PathVariable Long id,
                                                    @Valid @RequestBody TagRequestDto dto) {
        return ResponseEntity.ok(tagService.renameTag(id, dto));
    }

    @Operation(summary = "თეგის წაშლა (Soft Delete)", description = "ცვლის isDeleted ველს true-ზე და ამოიღებს თეგს ყველა მასალიდან, რომელზეც იყო მიბმული")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }
}
