package cm.savoirplus.auth.service;

import cm.savoirplus.auth.config.JwtService;
import cm.savoirplus.auth.dto.AuthResponse;
import cm.savoirplus.auth.dto.LoginRequest;
import cm.savoirplus.auth.dto.SignupRequest;
import cm.savoirplus.auth.dto.UserDto;
import cm.savoirplus.auth.entity.AppUser;
import cm.savoirplus.auth.entity.RevokedToken;
import cm.savoirplus.auth.exception.ApiException;
import cm.savoirplus.auth.repository.AppUserRepository;
import cm.savoirplus.auth.repository.RevokedTokenRepository;
import io.jsonwebtoken.Claims;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logique d'inscription, connexion, déconnexion et renouvellement de jeton.
 */
@Service
public class AuthService {

    private final AppUserRepository users;
    private final RevokedTokenRepository revokedTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AppUserRepository users,
                       RevokedTokenRepository revokedTokens,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.users = users;
        this.revokedTokens = revokedTokens;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        String email = normalizeEmail(request.email());
        if (users.findByEmail(email).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Un compte existe déjà pour cet e-mail.");
        }
        if (request.classId() == null || request.classId() <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La classe est requise pour un élève.");
        }

        AppUser user = new AppUser();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole("eleve");
        user.setClassId(request.classId());
        user.setLangue(request.langue());
        user.setIsActive(true);
        users.save(user);

        String token = jwtService.generateToken(String.valueOf(user.getId()), user.getEmail(), user.getRole());
        return new AuthResponse(token, UserDto.from(user));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        AppUser user = users.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "E-mail ou mot de passe incorrect."));

        if (user.getIsActive() == null || !user.getIsActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Compte désactivé. Contactez l'administrateur.");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "E-mail ou mot de passe incorrect.");
        }

        user.setLastLoginAt(OffsetDateTime.now());
        users.save(user);

        String token = jwtService.generateToken(String.valueOf(user.getId()), user.getEmail(), user.getRole());
        return new AuthResponse(token, UserDto.from(user));
    }

    @Transactional
    public void logout(String token) {
        Claims claims = jwtService.parseToken(token);
        if (claims == null) {
            return; // jeton déjà invalide — aucun effet
        }
        String jti = claims.get("jti", String.class);
        if (jti == null || revokedTokens.existsByJti(jti)) {
            return;
        }
        RevokedToken revoked = new RevokedToken();
        revoked.setJti(jti);
        try {
            revoked.setUserId(Integer.valueOf(claims.getSubject()));
        } catch (Exception e) {
            revoked.setUserId(0); // utilisateur inconnu — conservé au cas où
        }
        java.util.Date exp = claims.getExpiration();
        revoked.setExpiresAt(exp != null ? OffsetDateTime.ofInstant(exp.toInstant(), java.time.ZoneOffset.UTC) : OffsetDateTime.now().plusMinutes(1));
        revokedTokens.save(revoked);
    }

    /**
     * Renouvelle le jeton : recharge l'utilisateur, ré-émet un jeton neuf
     * et retourne la vue complète (jeton + utilisateur).
     */
    @Transactional
    public AuthResponse refresh(String token) {
        Claims claims = jwtService.parseToken(token);
        if (claims == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Jeton invalide ou expiré.");
        }
        String jti = claims.get("jti", String.class);
        if (jti != null && revokedTokens.existsByJti(jti)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Jeton révoqué. Reconnexion requise.");
        }
        String subject = claims.getSubject();
        AppUser user = null;
        if (subject != null) {
            try {
                user = users.findById(Integer.parseInt(subject)).orElse(null);
            } catch (NumberFormatException e) {
                user = null;
            }
        }
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable.");
        }
        if (user.getIsActive() == null || !user.getIsActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Compte désactivé. Contactez l'administrateur.");
        }
        String newToken = jwtService.generateToken(String.valueOf(user.getId()), user.getEmail(), user.getRole());
        return new AuthResponse(newToken, UserDto.from(user));
    }

    private String normalizeEmail(String email) {
        if (email == null) return null;
        return email.trim().toLowerCase();
    }

    /** Utilisé par ProfileController (profil branch). */
    public void revokeExpiredTokens() {
        revokedTokens.deleteExpired(OffsetDateTime.now());
    }
}
