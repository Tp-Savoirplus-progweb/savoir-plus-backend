package cm.savoirplus.learning;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;

final class JwtTestTokens {

    static final String SECRET = "test-secret-for-learning-service-at-least-32-chars";

    private JwtTestTokens() {
    }

    static String pour(int userId) {
        return pour(userId, "ELEVE");
    }

    static String pour(int userId, String role) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role)
                .issuedAt(new Date(now))
                .expiration(new Date(now + 3600_000L))
                .signWith(key)
                .compact();
    }
}
