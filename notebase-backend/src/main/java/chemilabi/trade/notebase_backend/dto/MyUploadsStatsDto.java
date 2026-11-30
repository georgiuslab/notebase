package chemilabi.trade.notebase_backend.dto;

public record MyUploadsStatsDto(
        long total,
        long approved,
        long pending,
        long rejected
) {}
