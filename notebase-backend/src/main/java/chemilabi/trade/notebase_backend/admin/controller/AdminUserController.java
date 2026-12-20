package chemilabi.trade.notebase_backend.admin.controller;

import chemilabi.trade.notebase_backend.admin.dto.AdminUserListItemDto;
import chemilabi.trade.notebase_backend.admin.dto.BanUserRequest;
import chemilabi.trade.notebase_backend.admin.enums.AppRole;
import chemilabi.trade.notebase_backend.admin.enums.UserStatus;
import chemilabi.trade.notebase_backend.admin.service.AdminUserQueryService;
import chemilabi.trade.notebase_backend.dto.PageResponse;
import chemilabi.trade.notebase_backend.admin.dto.UpdateUserRoleRequest;
import chemilabi.trade.notebase_backend.admin.dto.UserBanResponseDto;
import chemilabi.trade.notebase_backend.admin.service.UserBanService;
import chemilabi.trade.notebase_backend.admin.service.UserDeleteService;
import chemilabi.trade.notebase_backend.admin.service.UserRoleService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserRoleService userRoleService;
    private final UserBanService userBanService;
    private final UserDeleteService userDeleteService;
    private final AdminUserQueryService adminUserQueryService;

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "იუზერების სია ადმინის პანელისთვის",
            description = "აბრუნებს keycloakId-ს, იმეილს, სახელს, გვარს, როლს, რეგისტრაციის თარიღს და სტატუსს (ACTIVE / BANNED). წაშლილი იუზერები არ შედის.")
    @GetMapping
    public ResponseEntity<PageResponse<AdminUserListItemDto>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(adminUserQueryService.getUsers(page, size));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "იუზერების ძებნა იმეილით",
            description = "ეძებს იმეილის ნაწილობრივი დამთხვევით (დიდი/პატარა ასოები არ განსხვავდება). " +
                    "დამატებით არასავალდებულო პარამეტრებია name (სახელისა და გვარის ნაწილობრივი დამთხვევა, ერთად ან ცალ-ცალკე, ნებისმიერი თანმიმდევრობით), " +
                    "role (USER, MODERATOR, ADMIN) და status (ACTIVE, BANNED).")
    @GetMapping("/search")
    public ResponseEntity<PageResponse<AdminUserListItemDto>> searchUsers(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) AppRole role,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(adminUserQueryService.searchUsers(email, name, role, status, page, size));
    }

    @PatchMapping("/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateUserRole(
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserRoleRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        String actorUserId = jwt.getSubject();
        assert actorUserId != null;
        userRoleService.changeUserRole(actorUserId, userId, request.role());

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{userId}/ban")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> banUser(
            @PathVariable String userId,
            @Valid @RequestBody BanUserRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        String actorUserId = jwt.getSubject();
        if (userId.equals(actorUserId)) {
            throw new AccessDeniedException("საკუთარი თავის დაბლოკვა აკრძალულია");
        }

        userBanService.banUser(userId, request.duration(), request.reason(), actorUserId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{userId}/ban")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> unbanUser(@PathVariable String userId,
                                          @AuthenticationPrincipal Jwt jwt) {
        userBanService.unbanUser(userId, jwt.getSubject());
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Operation(summary = "მოაქვს კონკრეტული იუზერის ბანის სტატუსი")
    @GetMapping("/{id}/banstatus")
    public ResponseEntity<UserBanResponseDto> getBannedUserInfo(@PathVariable String id){
        return ResponseEntity.ok().body(userBanService.getBannedUserInfo(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "ფრთხილად!!! რეალურად შლის იუზერს ქიქლოქის ბაზიდან, არ წარმოადგენს soft delete-ს!!!")
    @DeleteMapping("/{userId}/delete")
    public ResponseEntity<Void> deleteUser(@PathVariable String userId,
                                           @AuthenticationPrincipal Jwt jwt){
        userDeleteService.deleteUser(userId, jwt.getSubject());
        return ResponseEntity.ok().build();
    }
}
