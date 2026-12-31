package cm.savoirplus.auth.service;

import cm.savoirplus.auth.entity.AppUser;
import cm.savoirplus.auth.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crée le compte administrateur au démarrage s'il n'existe pas.
 *
 * Variables d'environnement :
 *   ADMIN_EMAIL    (défaut : admin@savoirplus.test)
 *   ADMIN_PASSWORD (défaut : Admin2026!)
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminInitializer(AppUserRepository users,
                            PasswordEncoder passwordEncoder,
                            @Value("${app.admin.email:admin@savoirplus.test}") String adminEmail,
                            @Value("${app.admin.password:Admin2026!}") String adminPassword) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail == null ? "" : adminEmail.trim().toLowerCase();
        this.adminPassword = adminPassword == null || adminPassword.isBlank() ? "Admin2026!" : adminPassword;
    }

    @Override
    public void run(String... args) {
        // Administrateurs existants ? on ne touche à rien
        if (users.existsByRole("admin")) {
            return;
        }
        AppUser admin = new AppUser();
        admin.setFullName("Administrateur");
        admin.setEmail(adminEmail);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole("admin");
        admin.setLangue("fr");
        admin.setClassId(null);
        admin.setIsActive(true);
        users.save(admin);
        log.info("Compte administrateur créé : {}", adminEmail);
    }
}
