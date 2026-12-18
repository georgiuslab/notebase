package chemilabi.trade.notebase_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FacultyUpdateDto(
        @NotBlank(message = "ფაკულტეტის სახელი არ უნდა იყოს ცარიელი")
        @Size(max = 255, message = "ფაკულტეტის სახელი ძალიან გრძელია")
        String name
) {}
