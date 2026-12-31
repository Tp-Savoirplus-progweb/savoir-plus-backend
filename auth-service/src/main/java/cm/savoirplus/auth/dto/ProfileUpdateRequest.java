package cm.savoirplus.auth.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Modification du profil : classe, langue, mot de passe.
 * Seuls les champs fournis sont mis à jour (null = inchangé).
 */
public record ProfileUpdateRequest(
        @Pattern(regexp = "fr|en", message = "Langue invalide (fr ou en).")
        String langue,

        Integer classId,

        @Size(min = 8, max = 100, message = "Le mot de passe doit contenir au moins 8 caractères.")
        String newPassword
) {}
