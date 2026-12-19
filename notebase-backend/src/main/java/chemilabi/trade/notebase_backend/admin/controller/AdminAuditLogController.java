package chemilabi.trade.notebase_backend.admin.controller;

import chemilabi.trade.notebase_backend.admin.dto.AuditLogDto;
import chemilabi.trade.notebase_backend.admin.service.AuditLogService;
import chemilabi.trade.notebase_backend.dto.PageResponse;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/admin/audit-logs")
@RequiredArgsConstructor
public class AdminAuditLogController {
    private final AuditLogService auditLogService;

    @Operation(summary = "სისტემური ჟურნალი",
            description = "აბრუნებს სისტემაში განხორციელებულ მოქმედებებს (დალაგებულს უახლესებით): დრო, ვინ (იმეილი და როლი), " +
                    "მოქმედება, target (მასალის სათაური ან იუზერის იმეილი) და details (მაგ. უარყოფის მიზეზი ან როლის ცვლილება). " +
                    "არასავალდებულო action ფილტრი: UPLOAD_MATERIAL, APPROVE_MATERIAL, REJECT_MATERIAL, DELETE_MATERIAL, " +
                    "CHANGE_ROLE, DISABLE_USER, ENABLE_USER, REPORT_MATERIAL, APPROVE_REPORT, REJECT_REPORT")
    @GetMapping
    public ResponseEntity<PageResponse<AuditLogDto>> getLogs(
            @RequestParam(required = false) AuditAction action,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(auditLogService.getLogs(action, page, size));
    }
}
