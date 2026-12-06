package chemilabi.trade.notebase_backend.moderator.dto;

import chemilabi.trade.notebase_backend.dto.MaterialResponseDto;

public record ModerationMaterialDetailDto(MaterialResponseDto material,
                                          String downloadUrl) {}
