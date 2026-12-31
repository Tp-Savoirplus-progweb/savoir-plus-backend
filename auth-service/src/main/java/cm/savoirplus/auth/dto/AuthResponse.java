package cm.savoirplus.auth.dto;

/** Réponse d'authentification : jeton + vue de l'utilisateur. */
public record AuthResponse(String token, String type, UserDto user) {

    public AuthResponse(String token, UserDto user) {
        this(token, "Bearer", user);
    }
}
