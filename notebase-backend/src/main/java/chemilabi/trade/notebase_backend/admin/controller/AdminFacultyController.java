package chemilabi.trade.notebase_backend.admin.controller;

import chemilabi.trade.notebase_backend.dto.FacultyCreateDto;
import chemilabi.trade.notebase_backend.dto.FacultyResponseDto;
import chemilabi.trade.notebase_backend.dto.FacultyUpdateDto;
import chemilabi.trade.notebase_backend.service.FacultyService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/faculties")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminFacultyController {
    private final FacultyService facultyService;

    @Operation(summary = "ახალი ფაკულტეტის დამატება", description = "ამატებს ახალ ფაკულტეტს ან აღადგენს ადრე წაშლილს")
    @PostMapping
    public ResponseEntity<FacultyResponseDto> createFaculty(@RequestBody FacultyCreateDto dto) {
        FacultyResponseDto created = facultyService.createFaculty(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "ფაკულტეტის სახელის შეცვლა", description = "ცვლის არსებული (აქტიური) ფაკულტეტის სახელს")
    @PutMapping("/{id}")
    public ResponseEntity<FacultyResponseDto> updateFaculty(@PathVariable Long id,
                                                            @Valid @RequestBody FacultyUpdateDto dto) {
        return ResponseEntity.ok(facultyService.updateFaculty(id, dto));
    }

    @Operation(summary = "ფაკულტეტის წაშლა (Soft Delete)", description = "ცვლის isDeleted ველს true-ზე")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFaculty(@PathVariable Long id) {
        facultyService.deleteFaculty(id);
        return ResponseEntity.noContent().build(); //204
    }
}
