package cm.savoirplus.auth.dto;

import cm.savoirplus.auth.entity.AppUser;

/** Vue complète du profil utilisateur (jamais de mot de passe). */
public record ProfileDto(
        Integer id,
        String fullName,
        String email,
        String role,
        String langue,
        Integer classId,
        String createdAt,
        String lastLoginAt) {

    public static ProfileDto from(AppUser user) {
        return new ProfileDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getLangue(),
                user.getClassId(),
                user.getCreatedAt() != null ? user.getCreatedAt().toString() : null,
                user.getLastLoginAt() != null ? user.getLastLoginAt().toString() : null
        );
    }
}
