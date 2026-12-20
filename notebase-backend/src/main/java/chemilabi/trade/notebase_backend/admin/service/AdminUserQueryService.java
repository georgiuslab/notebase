package chemilabi.trade.notebase_backend.admin.service;

import chemilabi.trade.notebase_backend.admin.dto.AdminUserListItemDto;
import chemilabi.trade.notebase_backend.admin.enums.AppRole;
import chemilabi.trade.notebase_backend.admin.enums.UserStatus;
import chemilabi.trade.notebase_backend.aws.S3Service;
import chemilabi.trade.notebase_backend.dto.PageResponse;
import chemilabi.trade.notebase_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AdminUserQueryService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final String DEFAULT_AVATAR_KEY = "defaults/user-profile.png";

    private final UserRepository userRepository;
    private final S3Service s3Service;

    @Transactional(readOnly = true)
    public PageResponse<AdminUserListItemDto> getUsers(int page, int size) {
        return searchUsers(null, null, null, null, page, size);
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminUserListItemDto> searchUsers(String email, String name, AppRole role,
                                                          UserStatus status, int page, int size) {
        return toResponse(userRepository.findAllForAdmin(
                Instant.now(),
                role != null,
                role != null ? role : AppRole.USER,
                status == UserStatus.BANNED,
                status == UserStatus.ACTIVE,
                normalizeText(name),
                normalizeText(email),
                toPageable(page, size)));
    }

    private String normalizeText(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return escapeLike(value.trim().replaceAll("\\s+", " "));
    }

    private String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    private PageResponse<AdminUserListItemDto> toResponse(Page<AdminUserListItemDto> page) {
        return PageResponse.from(page.map(user -> user.withAvatar(resolveAvatarUrl(user.avatar()))));
    }

    private String resolveAvatarUrl(String avatarKey) {
        String key = (avatarKey != null && !avatarKey.isBlank()) ? avatarKey : DEFAULT_AVATAR_KEY;
        return s3Service.generatePresignedDownloadUrl(key);
    }

    private Pageable toPageable(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
    }
}
