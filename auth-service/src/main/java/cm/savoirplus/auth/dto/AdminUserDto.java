package cm.savoirplus.auth.dto;

import cm.savoirplus.auth.entity.AppUser;

/** Un élève vu par l'admin (jamais de mot de passe). */
public record AdminUserDto(
        Integer id,
        String fullName,
        String email,
        Integer classId,
        String langue,
        boolean active,
        String createdAt,
        String lastLoginAt) {

    public static AdminUserDto from(AppUser user) {
        return new AdminUserDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getClassId(),
                user.getLangue(),
                Boolean.TRUE.equals(user.getIsActive()),
                user.getCreatedAt() != null ? user.getCreatedAt().toString() : null,
                user.getLastLoginAt() != null ? user.getLastLoginAt().toString() : null
        );
    }
}
