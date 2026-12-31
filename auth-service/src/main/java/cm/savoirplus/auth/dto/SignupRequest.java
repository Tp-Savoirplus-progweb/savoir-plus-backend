package cm.savoirplus.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Inscription d'un élève.
 * pays / système / classe : la classe sert de référence logique
 * vers le catalogue (les pays et systèmes en découlent via la classe).
 */
public record SignupRequest(
        @NotBlank(message = "Le nom complet est requis.")
        @Size(max = 120, message = "Le nom ne peut pas dépasser 120 caractères.")
        String fullName,

        @NotBlank(message = "L'e-mail est requis.")
        @Email(message = "L'e-mail est invalide.")
        @Size(max = 255, message = "L'e-mail ne peut pas dépasser 255 caractères.")
        String email,

        @NotBlank(message = "Le mot de passe est requis.")
        @Size(min = 8, max = 100, message = "Le mot de passe doit contenir au moins 8 caractères.")
        String password,

        @NotBlank(message = "La langue est requise.")
        @Pattern(regexp = "fr|en", message = "Langue invalide (fr ou en).")
        String langue,

        @NotNull(message = "La classe est requise pour un élève.")
        Integer classId
) {}
