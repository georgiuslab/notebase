package chemilabi.trade.notebase_backend.admin.controller;

import chemilabi.trade.notebase_backend.admin.dto.AdminFacultyListItemDto;
import chemilabi.trade.notebase_backend.dto.FacultyCreateDto;
import chemilabi.trade.notebase_backend.dto.FacultyResponseDto;
import chemilabi.trade.notebase_backend.dto.FacultyUpdateDto;
import chemilabi.trade.notebase_backend.dto.PageResponse;
import chemilabi.trade.notebase_backend.service.FacultyService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/faculties")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminFacultyController {
    private final FacultyService facultyService;

    @Operation(summary = "ფაკულტეტების სია ადმინის პანელისთვის")
    @GetMapping
    public ResponseEntity<PageResponse<AdminFacultyListItemDto>> getFaculties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(facultyService.getFacultiesForAdmin(page, size));
    }

    @Operation(summary = "ახალი ფაკულტეტის დამატება", description = "ამატებს ახალ ფაკულტეტს ან აღადგენს ადრე წაშლილს.")
    @PostMapping
    public ResponseEntity<FacultyResponseDto> createFaculty(@RequestBody FacultyCreateDto dto,
                                                            @AuthenticationPrincipal Jwt jwt) {
        FacultyResponseDto created = facultyService.createFaculty(dto, jwt.getSubject());
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "ფაკულტეტის სახელის შეცვლა", description = "ცვლის არსებული (აქტიური) ფაკულტეტის სახელს.")
    @PutMapping("/{id}")
    public ResponseEntity<FacultyResponseDto> updateFaculty(@PathVariable Long id,
                                                            @Valid @RequestBody FacultyUpdateDto dto,
                                                            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(facultyService.updateFaculty(id, dto, jwt.getSubject()));
    }

    @Operation(summary = "ფაკულტეტის წაშლა (Soft Delete)", description = "ცვლის isDeleted ველს true-ზე.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFaculty(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        facultyService.deleteFaculty(id, jwt.getSubject());
        return ResponseEntity.ok().build();
    }
}
