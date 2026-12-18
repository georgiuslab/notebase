package chemilabi.trade.notebase_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TagRequestDto(
        @NotBlank(message = "თეგის სახელი არ უნდა იყოს ცარიელი")
        @Size(max = 100, message = "თეგის სახელი არ უნდა აღემატებოდეს 100 სიმბოლოს")
        String name
) {}
