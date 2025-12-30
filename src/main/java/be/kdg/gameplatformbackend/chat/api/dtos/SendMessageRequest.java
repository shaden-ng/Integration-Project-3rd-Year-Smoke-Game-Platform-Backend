package be.kdg.gameplatformbackend.chat.api.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(
        @NotBlank(message = "Message content cannot be empty")
        @Size(max = 1000, message = "Message content cannot exceed 1000 characters")
        String content
) {}