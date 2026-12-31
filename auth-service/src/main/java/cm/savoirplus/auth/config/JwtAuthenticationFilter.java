package cm.savoirplus.auth.config;

import cm.savoirplus.auth.entity.AppUser;
import cm.savoirplus.auth.repository.AppUserRepository;
import cm.savoirplus.auth.repository.RevokedTokenRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import io.jsonwebtoken.Claims;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Lit le jeton Bearer, vérifie la signature et la liste des jetons révoqués
 * puis place l'utilisateur authentifié dans le SecurityContext.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final RevokedTokenRepository revokedTokens;
    private final AppUserRepository users;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   RevokedTokenRepository revokedTokens,
                                   AppUserRepository users) {
        this.jwtService = jwtService;
        this.revokedTokens = revokedTokens;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            Claims claims = jwtService.parseToken(token);
            if (claims != null) {
                String jti = claims.get("jti", String.class);
                boolean revoked = jti != null && revokedTokens.existsByJti(jti);
                if (!revoked) {
                    String subject = claims.getSubject();
                    try {
                        int userId = Integer.parseInt(subject);
                        AppUser user = users.findById(userId).orElse(null);
                        if (user != null && Boolean.TRUE.equals(user.getIsActive())) {
                            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                    user,
                                    null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().toUpperCase())));
                            auth.setDetails(claims);
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        }
                    } catch (NumberFormatException ignored) {
                        // sub non numérique — jeton non exploitable
                    }
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
