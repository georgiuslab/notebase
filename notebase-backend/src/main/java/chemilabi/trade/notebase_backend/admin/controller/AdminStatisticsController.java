package chemilabi.trade.notebase_backend.admin.controller;

import chemilabi.trade.notebase_backend.admin.dto.AdminStatisticsDto;
import chemilabi.trade.notebase_backend.admin.service.AdminStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatisticsController {
    private final AdminStatisticsService adminStatisticsService;

    @Operation(summary = "მოაქვს ატვირთული მასალების, ყველა მომხმარებლისა და მოლოდინში მყოფი მასალების რაოდენობა",
            description = "სტატისტიკაში არ შედის წაშლილი და დარეჯექტებული მასალები. თუმცა შედის ბან დადებული იუზერები")
    @GetMapping("/uploads")
    public ResponseEntity<AdminStatisticsDto> getAdminStatistics(){
        return ResponseEntity.ok(adminStatisticsService.getAdminStatistics());
    }
}
