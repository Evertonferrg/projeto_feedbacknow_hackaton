package br.com.feedbacknow.api_feedbacknow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Username é obrigatorio")
        String username,

        @NotBlank(message = "Password é obrigatorio")
        @Size(min = 6, message = "Password deve ter no mínimo 6 caracteres")
        String password
) {
}
