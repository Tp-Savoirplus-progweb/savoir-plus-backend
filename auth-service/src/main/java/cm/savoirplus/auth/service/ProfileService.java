package cm.savoirplus.auth.service;

import cm.savoirplus.auth.dto.ChangePasswordRequest;
import cm.savoirplus.auth.dto.ProfileDto;
import cm.savoirplus.auth.dto.ProfileUpdateRequest;
import cm.savoirplus.auth.entity.AppUser;
import cm.savoirplus.auth.exception.ApiException;
import cm.savoirplus.auth.repository.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Profil : classe, langue, mot de passe.
 */
@Service
public class ProfileService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public ProfileService(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public ProfileDto getProfile(AppUser user) {
        return ProfileDto.from(user);
    }

    @Transactional
    public ProfileDto updateProfile(AppUser user, ProfileUpdateRequest request) {
        if (request == null) {
            return ProfileDto.from(user);
        }
        if (request.langue() != null) {
            user.setLangue(request.langue().toLowerCase());
        }
        if (request.classId() != null) {
            if (request.classId() <= 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Identifiant de classe invalide.");
            }
            user.setClassId(request.classId());
        }
        if (request.newPassword() != null && !request.newPassword().isBlank()) {
            if (request.newPassword().length() < 8) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Le mot de passe doit contenir au moins 8 caractères.");
            }
            user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        }
        users.save(user);
        return ProfileDto.from(user);
    }

    @Transactional
    public void changePassword(AppUser user, ChangePasswordRequest request) {
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Le mot de passe actuel est incorrect.");
        }
        if (request.newPassword() == null || request.newPassword().length() < 8) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Le mot de passe doit contenir au moins 8 caractères.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        users.save(user);
    }
}
