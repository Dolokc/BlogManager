package org.example.ToolClass;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@NoArgsConstructor
@Component
public class JwtUtil {

    private static final String SECRET = "zdtGK3C0m9OHG4SuDc6AYWzhBp9KtRgq";

    private final SecretKey signature =
            Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    public String GetToken(Long userId, String name) {
        String jwt = Jwts.builder()
                .subject(userId.toString())
                .claim("id", userId)
                .claim("name", name)
                .signWith(signature)
                .compact();
        return jwt;
    }

    public Claims ParseToken(String token) {
        return Jwts.parser()
                .verifyWith(signature)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long GetUserId(String token) {
        return Long.parseLong(ParseToken(token).getSubject());
    }

    public Boolean ValidataToken(String token){
        try {
            ParseToken(token);
            return true;
        }catch (Exception e){
            return false;
        }
    }
}
