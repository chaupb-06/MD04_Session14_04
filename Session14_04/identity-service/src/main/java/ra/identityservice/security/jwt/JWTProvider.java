package ra.identityservice.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import ra.identityservice.security.principal.CustomUserDetails;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Component
public class JWTProvider {
    @Value("${jwt-secret}")
    private String secret;
    @Value("${jwt-expiration}")
    private Long expiration;
    @Value("${jwt-refresh-expiration}")
    private Long refreshExpiration;

    public String generateToken(CustomUserDetails customUserDetails) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", customUserDetails.getUsername());
        claims.put("role", customUserDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .claims(claims)
                .subject(customUserDetails.getUsername())
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(key)
                .compact();
    }
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    public String getJtiFromToken(String token) {
        return extractClaims(token).getId();
    }
    public Date getExtractExpiration(String token) {
        return extractClaims(token).getExpiration();
    }
    public String getUsernameFromToken(String token) {
        return extractClaims(token).getSubject();
    }
    public Boolean validateToken(String token) {
        try {
            extractClaims(token);
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }
}
