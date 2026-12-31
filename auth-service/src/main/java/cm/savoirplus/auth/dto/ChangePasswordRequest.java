package cm.savoirplus.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Changement de mot de passe : actuel + nouveau. */
public record ChangePasswordRequest(
        @NotBlank(message = "Le mot de passe actuel est requis.")
        String currentPassword,

        @NotBlank(message = "Le nouveau mot de passe est requis.")
        @Size(min = 8, max = 100, message = "Le mot de passe doit contenir au moins 8 caractères.")
        String newPassword
) {}
