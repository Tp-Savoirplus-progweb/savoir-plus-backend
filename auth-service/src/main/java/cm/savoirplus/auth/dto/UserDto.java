package cm.savoirplus.auth.dto;

import cm.savoirplus.auth.entity.AppUser;

/** Vue publique d'un utilisateur (jamais de mot de passe). */
public record UserDto(Integer id, String fullName, String email, String role, String langue, Integer classId) {

    public static UserDto from(AppUser u) {
        return new UserDto(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.getLangue(), u.getClassId());
    }
}
