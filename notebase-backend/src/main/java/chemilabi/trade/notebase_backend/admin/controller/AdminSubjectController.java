package chemilabi.trade.notebase_backend.admin.controller;

import chemilabi.trade.notebase_backend.dto.PageResponse;
import chemilabi.trade.notebase_backend.dto.SubjectCreateDto;
import chemilabi.trade.notebase_backend.dto.SubjectResponseDto;
import chemilabi.trade.notebase_backend.dto.SubjectUpdateDto;
import chemilabi.trade.notebase_backend.service.SubjectService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/subjects")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminSubjectController {

    private final SubjectService subjectService;

    @Operation(summary = "საგნების სია ადმინის პანელისთვის")
    @GetMapping
    public ResponseEntity<PageResponse<SubjectResponseDto>> getSubjects(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(subjectService.getSubjectsForAdmin(page, size));
    }

    @Operation(summary = "ახალი საგნის დამატება", description = "ამატებს საგანს არსებულ (აქტიურ) ფაკულტეტზე. ერთ ფაკულტეტზე ორი ერთნაირი სახელის საგანი ვერ იქნება.")
    @PostMapping
    public ResponseEntity<SubjectResponseDto> createSubject(@Valid @RequestBody SubjectCreateDto dto,
                                                            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(subjectService.createSubject(dto, jwt.getSubject()));
    }

    @Operation(summary = "საგნის რედაქტირება", description = "ცვლის საგნის სახელს და/ან ფაკულტეტს. გადმოუცემელი ველი უცვლელი რჩება, ერთი ველი მაინც სავალდებულოა.")
    @PatchMapping("/{id}")
    public ResponseEntity<SubjectResponseDto> updateSubject(@PathVariable Long id,
                                                            @Valid @RequestBody SubjectUpdateDto dto,
                                                            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(subjectService.updateSubject(id, dto, jwt.getSubject()));
    }

    @Operation(summary = "საგნის წაშლა (Soft Delete)", description = "ცვლის isDeleted ველს true-ზე. არსებული მასალები საგანზე რჩება მიბმული.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        subjectService.deleteSubject(id, jwt.getSubject());
        return ResponseEntity.ok().build();
    }
}
