package chemilabi.trade.notebase_backend.admin.dto;

public record AdminStatisticsDto (
    long uploadsCount,
    long usersCount,
    long pendingMaterialsCount
){}
