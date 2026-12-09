package chemilabi.trade.notebase_backend.admin.dto;

import chemilabi.trade.notebase_backend.admin.enums.BanDuration;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BanUserRequest(
        @NotNull(message = "დაბლოკვის ვადა აუცილებელია")
        BanDuration duration,

        @Size(max = 500, message = "მიზეზი არ უნდა აღემატებოდეს 500 სიმბოლოს")
        String reason
) {}