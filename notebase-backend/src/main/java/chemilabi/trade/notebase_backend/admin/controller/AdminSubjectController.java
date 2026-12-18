package chemilabi.trade.notebase_backend.admin.controller;

import chemilabi.trade.notebase_backend.dto.SubjectCreateDto;
import chemilabi.trade.notebase_backend.dto.SubjectResponseDto;
import chemilabi.trade.notebase_backend.dto.SubjectUpdateDto;
import chemilabi.trade.notebase_backend.service.SubjectService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/subjects")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminSubjectController {

    private final SubjectService subjectService;

    @Operation(summary = "ახალი საგნის დამატება", description = "ამატებს საგანს არსებულ (აქტიურ) ფაკულტეტზე. ერთ ფაკულტეტზე ორი ერთნაირი სახელის საგანი ვერ იქნება")
    @PostMapping
    public ResponseEntity<SubjectResponseDto> createSubject(@Valid @RequestBody SubjectCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subjectService.createSubject(dto));
    }

    @Operation(summary = "საგნის რედაქტირება", description = "ცვლის საგნის სახელს და/ან ფაკულტეტს. გადმოუცემელი ველი უცვლელი რჩება, ერთი ველი მაინც სავალდებულოა")
    @PatchMapping("/{id}")
    public ResponseEntity<SubjectResponseDto> updateSubject(@PathVariable Long id,
                                                            @Valid @RequestBody SubjectUpdateDto dto) {
        return ResponseEntity.ok(subjectService.updateSubject(id, dto));
    }

    @Operation(summary = "საგნის წაშლა (Soft Delete)", description = "ცვლის isDeleted ველს true-ზე. არსებული მასალები საგანზე რჩება მიბმული")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id) {
        subjectService.deleteSubject(id);
        return ResponseEntity.noContent().build();
    }
}
