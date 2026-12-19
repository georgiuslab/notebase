package chemilabi.trade.notebase_backend.admin.service;

import chemilabi.trade.notebase_backend.admin.dto.AdminStatisticsDto;
import chemilabi.trade.notebase_backend.model.enums.MaterialStatus;
import chemilabi.trade.notebase_backend.repository.MaterialRepository;
import chemilabi.trade.notebase_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminStatisticsService {
    private final MaterialRepository materialRepository;
    private final UserRepository userRepository;

    public AdminStatisticsDto getAdminStatistics(){
        long approvedMaterialsCount = materialRepository.countByStatus(MaterialStatus.APPROVED);
        long pendingMaterialsCount = materialRepository.countByStatus(MaterialStatus.PENDING);
        long activeUsersCount = userRepository.countUsers();

        return new AdminStatisticsDto(
                approvedMaterialsCount,
                activeUsersCount,
                pendingMaterialsCount
        );
    }
}
