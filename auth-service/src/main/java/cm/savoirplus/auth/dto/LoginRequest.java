package cm.savoirplus.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "L'e-mail est requis.")
        @Email(message = "L'e-mail est invalide.")
        String email,

        @NotBlank(message = "Le mot de passe est requis.")
        @Size(min = 1, max = 100, message = "Le mot de passe ne peut pas dépasser 100 caractères.")
        String password
) {}
