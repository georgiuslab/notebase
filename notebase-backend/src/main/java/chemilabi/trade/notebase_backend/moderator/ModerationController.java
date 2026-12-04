package chemilabi.trade.notebase_backend.moderator;

import chemilabi.trade.notebase_backend.dto.RejectMaterialRequest;
import chemilabi.trade.notebase_backend.dto.RejectionReasonDto;
import chemilabi.trade.notebase_backend.model.enums.RejectionReason;
import chemilabi.trade.notebase_backend.service.MaterialService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/moderation/materials")
@PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
public class ModerationController {

    private final MaterialService materialService;

    @Operation(summary = "მასალის დადასტურება",
            description = "PENDING სტატუსის მასალა გადადის APPROVED სტატუსზე, ინახება მოდერატორის ID და თარიღი")
    @PatchMapping("/{id}/approve")
    public ResponseEntity<Void> approveMaterial(@PathVariable Long id,
                                                @AuthenticationPrincipal Jwt jwt) {
        materialService.approveMaterial(id, jwt.getSubject());
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "მასალის უარყოფა",
            description = "PENDING სტატუსის მასალა გადადის REJECTED სტატუსზე, ინახება მოდერატორის ID, თარიღი, მიზეზი და განმარტება")
    @PatchMapping("/{id}/reject")
    public ResponseEntity<Void> rejectMaterial(@PathVariable Long id,
                                               @Valid @RequestBody RejectMaterialRequest request,
                                               @AuthenticationPrincipal Jwt jwt) {
        materialService.rejectMaterial(id, jwt.getSubject(), request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/rejection-reasons")
    public ResponseEntity<List<RejectionReasonDto>> getRejectionReasons() {
        List<RejectionReasonDto> rejectionReasons = Arrays.stream(RejectionReason.values())
                .map(RejectionReasonDto::from)
                .toList();
        return ResponseEntity.ok(rejectionReasons);
    }
}
