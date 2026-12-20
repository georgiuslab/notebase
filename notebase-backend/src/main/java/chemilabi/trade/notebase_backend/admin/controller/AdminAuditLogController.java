package chemilabi.trade.notebase_backend.admin.controller;

import chemilabi.trade.notebase_backend.admin.dto.AuditLogDto;
import chemilabi.trade.notebase_backend.admin.service.AuditLogService;
import chemilabi.trade.notebase_backend.dto.PageResponse;
import chemilabi.trade.notebase_backend.model.enums.AuditAction;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/admin/audit-logs")
@RequiredArgsConstructor
public class AdminAuditLogController {
    private final AuditLogService auditLogService;

    @Operation(summary = "სისტემური ჟურნალი",
            description = "აბრუნებს სისტემაში განხორციელებულ ქმედებებს (დალაგებულს უახლესების მიხედვით): დრო, ავტორი (იმეილი და როლი), " +
                    "მოქმედება, target (მასალის სათაური ან იუზერის იმეილი) და details (მაგ. უარყოფის მიზეზი ან როლის ცვლილება). " +
                    "დროის ფორმატი: dd-MM-yyyy")
    @GetMapping
    public ResponseEntity<PageResponse<AuditLogDto>> getLogs(
            @RequestParam(required = false) AuditAction action,
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(auditLogService.getLogs(action, actor, from, to, page, size));
    }
}
