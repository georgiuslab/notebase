package chemilabi.trade.notebase_backend.user;

import chemilabi.trade.notebase_backend.dto.MyUploadsResponseDto;
import chemilabi.trade.notebase_backend.dto.MyUploadsStatsDto;
import chemilabi.trade.notebase_backend.dto.PageResponse;
import chemilabi.trade.notebase_backend.model.enums.MaterialStatus;
import chemilabi.trade.notebase_backend.service.MaterialService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserPageController {
    private final MaterialService materialService;

    @Operation(summary = "იუზერის მიერ ატვირთული მასალების წამოღება",
            description = "იუზერის გვერდისთვის მოაქვს მასალების სია")
    @GetMapping("/my-uploads")
    public ResponseEntity<PageResponse<MyUploadsResponseDto>> getMyUploads(
            Principal principal,
            @RequestParam(required = false) MaterialStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort
    ) {
        String[] sortParts = sort.split(",");
        String sortField = sortParts[0];
        Sort.Direction direction = (sortParts.length > 1 && "asc".equalsIgnoreCase(sortParts[1]))
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));
        JwtAuthenticationToken jwtToken = (JwtAuthenticationToken) principal;
        String keycloakId = jwtToken.getToken().getSubject();
        PageResponse<MyUploadsResponseDto> myUploads = materialService.getMyUploads(keycloakId, status, pageable);
        return ResponseEntity.ok(myUploads);
    }

    @Operation(summary = "მომხმარებლის სტატისტიკების წამოღება",
            description = "აბრუნებს მომხმარებლის მიერ ატვირთული მასალების სტატისტიკას")
    @GetMapping("/my-uploads/stats")
    public ResponseEntity<MyUploadsStatsDto> getMyUploadsStats(Principal principal) {
        JwtAuthenticationToken jwtToken = (JwtAuthenticationToken) principal;
        String keycloakId = jwtToken.getToken().getSubject();
        return ResponseEntity.ok(materialService.getMyUploadsStats(keycloakId));
    }

    @Operation(summary = "საკუთარი მასალის წაშლა", description = "მომხმარებელს შეუძლია წაშალოს მხოლოდ მის მიერ ატვირთული მასალა")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable Long id, Principal principal) {
        JwtAuthenticationToken jwtToken = (JwtAuthenticationToken) principal;
        materialService.deleteMaterial(id, jwtToken);
        return ResponseEntity.ok().build();
    }
}
