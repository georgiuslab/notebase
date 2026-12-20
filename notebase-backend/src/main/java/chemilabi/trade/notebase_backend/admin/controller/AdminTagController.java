package chemilabi.trade.notebase_backend.admin.controller;

import chemilabi.trade.notebase_backend.dto.TagRequestDto;
import chemilabi.trade.notebase_backend.dto.TagResponseDto;
import chemilabi.trade.notebase_backend.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/tags")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminTagController {

    private final TagService tagService;

    @Operation(summary = "ახალი თეგის დამატება", description = "სახელი უნიკალური უნდა იყოს " +
            "(თუ ლათინურად შეიყვანთ, დიდ და პატარა ასოებს შორის სხვაობა არაა).")
    @PostMapping
    public ResponseEntity<TagResponseDto> createTag(@Valid @RequestBody TagRequestDto dto,
                                                    @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(tagService.createTag(dto, jwt.getSubject()));
    }

    @Operation(summary = "თეგის სახელის შეცვლა")
    @PutMapping("/{id}")
    public ResponseEntity<TagResponseDto> renameTag(@PathVariable Long id,
                                                    @Valid @RequestBody TagRequestDto dto,
                                                    @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(tagService.renameTag(id, dto, jwt.getSubject()));
    }

    @Operation(summary = "თეგის წაშლა (Soft Delete)", description = "ცვლის isDeleted ველს true-ზე. მასალებთან კავშირი რჩება, ამიტომ თეგის აღდგენისას ისევ დაუბრუნდება იმავე მასალებს.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        tagService.deleteTag(id, jwt.getSubject());
        return ResponseEntity.ok().build();
    }
}
