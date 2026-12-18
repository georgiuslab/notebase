package chemilabi.trade.notebase_backend.admin.service;

import chemilabi.trade.notebase_backend.admin.dto.AdminUserListItemDto;
import chemilabi.trade.notebase_backend.dto.PageResponse;
import chemilabi.trade.notebase_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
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

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PageResponse<AdminUserListItemDto> getUsers(int page, int size) {
        return PageResponse.from(userRepository.findAllForAdmin(Instant.now(), toPageable(page, size)));
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminUserListItemDto> searchByEmail(String email, int page, int size) {
        if (email == null || email.isBlank()) {
            return getUsers(page, size);
        }
        String escaped = email.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return PageResponse.from(
                userRepository.searchByEmailForAdmin(escaped, Instant.now(), toPageable(page, size)));
    }

    private Pageable toPageable(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
    }
}
