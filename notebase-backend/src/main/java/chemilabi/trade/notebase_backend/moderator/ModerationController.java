package chemilabi.trade.notebase_backend.moderator;

import chemilabi.trade.notebase_backend.dto.RejectMaterialRequest;
import chemilabi.trade.notebase_backend.dto.RejectionReasonDto;
import chemilabi.trade.notebase_backend.model.enums.RejectionReason;
import chemilabi.trade.notebase_backend.moderator.dto.ModerationMaterialDetailDto;
import chemilabi.trade.notebase_backend.moderator.dto.PendingMaterialsDto;
import chemilabi.trade.notebase_backend.moderator.dto.ReportListDto;
import chemilabi.trade.notebase_backend.moderator.dto.ReportedMaterialDetailDto;
import chemilabi.trade.notebase_backend.service.MaterialService;
import chemilabi.trade.notebase_backend.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Arrays;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/moderation/materials")
@PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
public class ModerationController {

    private final MaterialService materialService;
    private final ReportService reportService;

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
    @Operation(summary = "Rejection Reasons List",
            description = "აბრუნებს მასალის უარყოფის მიზეზების სიას")
    @GetMapping("/rejection-reasons")
    public ResponseEntity<List<RejectionReasonDto>> getRejectionReasons() {
        List<RejectionReasonDto> rejectionReasons = Arrays.stream(RejectionReason.values())
                .map(RejectionReasonDto::from)
                .toList();
        return ResponseEntity.ok(rejectionReasons);
    }

    @Operation(summary = "PENDING მასალების სია",
            description = "აბრუნებს მოდერაციის რიგში მყოფ PENDING სტატუსის მასალებს")
    @GetMapping("/pending")
    public ResponseEntity<List<PendingMaterialsDto>> getPendingMaterials(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt != null ? jwt.getSubject() : null;
        return ResponseEntity.ok(materialService.getPendingMaterials(keycloakId));
    }

    @Operation(summary = "PENDING მასალის სრული ნახვა",
            description = "აბრუნებს კონკრეტული PENDING მასალის დეტალებს და S3 გადმოწერის ბმულს")
    @GetMapping("/{id}")
    public ResponseEntity<ModerationMaterialDetailDto> getPendingMaterialById(@PathVariable Long id,
                                                                              @AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt != null ? jwt.getSubject() : null;
        return ResponseEntity.ok(materialService.getPendingMaterialById(id, keycloakId));
    }

    @Operation(summary = "აღნიშნულ ენდფოინთზე წვდომა აქვს სამივე დონის მომხმარებელს, თუმცა იუზერი შლის მხოლოდ საკუთარ" +
            "მასალას, ხოლო ადმინი და მოდერატორი ნებისმიერი მომხმარებლისას")
    @PreAuthorize("hasAnyRole('USER', 'MODERATOR', 'ADMIN')")
    @DeleteMapping("/{id}/remove")
    public ResponseEntity<Void> deleteMaterial(@PathVariable Long id, Principal principal) {
        JwtAuthenticationToken jwtToken = (JwtAuthenticationToken) principal;
        materialService.deleteMaterial(id, jwtToken);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "გასაჩივრებული მასალის სრული გვერდი",
            description = "აბრუნებს კონკრეტული გასაჩივრებული მასალის დეტალებს, გადმოწერის ბმულს და მასზე არსებულ საჩივრებს")
    @GetMapping("/reported/{id}")
    public ResponseEntity<ReportedMaterialDetailDto> getReportedMaterialById(@PathVariable Long id) {
        return ResponseEntity.ok(materialService.getReportedMaterialById(id));
    }

    @Operation(summary = "პენდინგზე მდგომი რეპორტების სია")
    @GetMapping("/reports")
    public ResponseEntity<List<ReportListDto>> getPendingReports() {
        return ResponseEntity.ok(reportService.getPendingReports());
    }

    @Operation(summary = "რეპორტის უარყოფა და მასალის დატოვება")
    @PatchMapping("/report/{id}/reject")
    public ResponseEntity<Void> rejectReport(@PathVariable Long id,
                                             @AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt != null ? jwt.getSubject() : null;
        reportService.rejectReport(id, keycloakId);
        return  ResponseEntity.ok().build();
    }

    @Operation(summary = "რეპორტის დადასტურება, მასალა იშლება (SoftDelete)")
    @PatchMapping("/report/{id}/approve")
    public ResponseEntity<Void> approveReport(@PathVariable Long id,
                                              @AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt != null ? jwt.getSubject() : null;
        return ResponseEntity.ok(reportService.approveReport(id, keycloakId));
    }
}
