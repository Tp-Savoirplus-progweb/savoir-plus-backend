package cm.savoirplus.auth.controller;

import cm.savoirplus.auth.dto.ChangePasswordRequest;
import cm.savoirplus.auth.dto.ProfileDto;
import cm.savoirplus.auth.dto.ProfileUpdateRequest;
import cm.savoirplus.auth.entity.AppUser;
import cm.savoirplus.auth.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    /** GET /auth/me — profil courant. */
    @GetMapping("/me")
    public ResponseEntity<ProfileDto> me(Authentication auth) {
        AppUser user = (AppUser) auth.getPrincipal();
        return ResponseEntity.ok(profileService.getProfile(user));
    }

    /** PATCH /auth/profile — met à jour langue / classe / mot de passe. */
    @PatchMapping("/profile")
    public ResponseEntity<ProfileDto> updateProfile(@Valid @RequestBody ProfileUpdateRequest request, Authentication auth) {
        AppUser user = (AppUser) auth.getPrincipal();
        return ResponseEntity.ok(profileService.updateProfile(user, request));
    }

    /** POST /auth/profile/password — change le mot de passe. */
    @PostMapping("/profile/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request, Authentication auth) {
        AppUser user = (AppUser) auth.getPrincipal();
        profileService.changePassword(user, request);
        return ResponseEntity.noContent().build();
    }
}
