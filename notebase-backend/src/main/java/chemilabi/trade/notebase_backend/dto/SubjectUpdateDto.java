package chemilabi.trade.notebase_backend.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SubjectUpdateDto(
        @Pattern(regexp = ".*\\S.*", message = "საგნის სახელი არ უნდა იყოს ცარიელი")
        @Size(max = 255, message = "საგნის სახელი ძალიან გრძელია")
        String name,

        Long facultyId
) {}
