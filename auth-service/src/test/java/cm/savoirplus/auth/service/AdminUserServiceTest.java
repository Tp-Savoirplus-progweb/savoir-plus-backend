package cm.savoirplus.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.savoirplus.auth.dto.AdminUserDto;
import cm.savoirplus.auth.entity.AppUser;
import cm.savoirplus.auth.exception.ApiException;
import cm.savoirplus.auth.repository.AppUserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

/** Tests des règles, sans base de données : le repository est simulé par Mockito. */
@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private AppUserRepository users;

    @InjectMocks
    private AdminUserService service;

    private AppUser compte(String role) {
        AppUser user = new AppUser();
        user.setId(7);
        user.setFullName("Amina Njoya");
        user.setRole(role);
        return user;
    }

    @Test
    void listeAvecRechercheVideEtTailleLimitee() {
        ArgumentCaptor<Pageable> page = ArgumentCaptor.forClass(Pageable.class);
        when(users.searchStudents(eq(""), isNull(), isNull(), page.capture()))
                .thenReturn(new PageImpl<>(List.of(compte("eleve"))));

        service.listStudents(null, null, null, -3, 500);

        assertEquals(0, page.getValue().getPageNumber());
        assertEquals(50, page.getValue().getPageSize());
    }

    @Test
    void desactiveUnEleve() {
        when(users.findById(7)).thenReturn(Optional.of(compte("eleve")));

        AdminUserDto resultat = service.changeStatus(7, false);

        assertFalse(resultat.active());
        verify(users).save(any(AppUser.class));
    }

    @Test
    void refuseDeDesactiverUnAdmin() {
        when(users.findById(7)).thenReturn(Optional.of(compte("admin")));

        ApiException erreur = assertThrows(ApiException.class, () -> service.changeStatus(7, false));

        assertEquals(HttpStatus.FORBIDDEN, erreur.getStatus());
        verify(users, never()).save(any());
    }

    @Test
    void eleveIntrouvableDonne404() {
        when(users.findById(99)).thenReturn(Optional.empty());

        ApiException erreur = assertThrows(ApiException.class, () -> service.changeStatus(99, false));

        assertEquals(HttpStatus.NOT_FOUND, erreur.getStatus());
    }
}
