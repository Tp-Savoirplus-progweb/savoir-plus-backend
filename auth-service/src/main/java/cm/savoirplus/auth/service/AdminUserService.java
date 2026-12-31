package cm.savoirplus.auth.service;

import cm.savoirplus.auth.dto.AdminUserDto;
import cm.savoirplus.auth.dto.UserPageDto;
import cm.savoirplus.auth.entity.AppUser;
import cm.savoirplus.auth.exception.ApiException;
import cm.savoirplus.auth.repository.AppUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestion des élèves par l'admin : liste, activation, désactivation.
 */
@Service
public class AdminUserService {

    private static final int TAILLE_MAX = 50;

    private final AppUserRepository users;

    public AdminUserService(AppUserRepository users) {
        this.users = users;
    }

    public UserPageDto listStudents(String search, Integer classId, Boolean active, int page, int size) {
        // Chaîne vide plutôt que null : PostgreSQL refuse un texte null dans LOWER.
        String texte = search == null ? "" : search.trim();
        // On corrige les valeurs impossibles : page négative, taille nulle ou trop grande.
        int numero = Math.max(page, 0);
        int taille = Math.min(Math.max(size, 1), TAILLE_MAX);
        // Du plus récent au plus ancien (l'id départage deux dates identiques).
        Sort tri = Sort.by(Sort.Direction.DESC, "createdAt", "id");

        Page<AppUser> resultat = users.searchStudents(texte, classId, active, PageRequest.of(numero, taille, tri));

        return new UserPageDto(
                resultat.getContent().stream().map(AdminUserDto::from).toList(),
                resultat.getTotalElements(),
                numero,
                resultat.getTotalPages());
    }

    @Transactional
    public AdminUserDto changeStatus(Integer id, boolean active) {
        AppUser user = users.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Élève introuvable."));
        if (!"eleve".equals(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Le compte d'un admin ne peut pas être modifié.");
        }
        user.setIsActive(active);
        users.save(user);
        return AdminUserDto.from(user);
    }
}
