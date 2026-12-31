package cm.savoirplus.auth.controller;

import cm.savoirplus.auth.dto.AuthResponse;
import cm.savoirplus.auth.dto.LoginRequest;
import cm.savoirplus.auth.dto.SignupRequest;
import cm.savoirplus.auth.exception.ApiException;
import cm.savoirplus.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** POST /auth/register — inscription d'un élève. */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody SignupRequest request) {
        AuthResponse response = authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** POST /auth/login — connexion, retourne un jeton JWT. */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /** POST /auth/logout — révoque le jeton Bearer courant. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        String token = extractBearer(authHeader);
        if (token == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Jeton manquant.");
        }
        authService.logout(token);
        return ResponseEntity.noContent().build();
    }

    /** POST /auth/refresh — émet un nouveau jeton pour le jeton valide courant. */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        String token = extractBearer(authHeader);
        if (token == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Jeton manquant.");
        }
        return ResponseEntity.ok(authService.refresh(token));
    }

    private String extractBearer(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        return authHeader.substring(7).trim();
    }
}
