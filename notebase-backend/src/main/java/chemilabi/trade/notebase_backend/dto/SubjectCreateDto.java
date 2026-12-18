package chemilabi.trade.notebase_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubjectCreateDto(
        @NotBlank(message = "საგნის სახელი არ უნდა იყოს ცარიელი")
        @Size(max = 255, message = "საგნის სახელი ძალიან გრძელია")
        String name,

        @NotNull(message = "ფაკულტეტის არჩევა სავალდებულოა")
        Long facultyId
) {}
