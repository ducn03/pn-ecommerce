package com.premiernuts.ecommerce.core.security;

import com.premiernuts.ecommerce.core.constants.SecurityConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class JwtHelper {

    private final SecretKey signingKey;

    public JwtHelper(@Value("${pn.jwt.secret-key}") String secretKey) {
        this.signingKey = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    @SuppressWarnings("unchecked")
    public UserPrincipal extractPrincipal(String token) {
        Claims claims = extractClaims(token);
        Number userIdNum = claims.get(SecurityConstants.CLAIM_USER_ID, Number.class);
        Long userId = null;
        if (userIdNum != null) {
            userId = userIdNum.longValue();
        }
        String username = claims.getSubject();
        Number companyIdNum = claims.get(SecurityConstants.CLAIM_COMPANY_ID, Number.class);
        Long companyId = null;
        if (companyIdNum != null) {
            companyId = companyIdNum.longValue();
        }
        List<String> roles = claims.get(SecurityConstants.CLAIM_ROLES, List.class);
        List<String> permissions = claims.get(SecurityConstants.CLAIM_PERMISSIONS, List.class);
        return new UserPrincipal(userId, username, companyId, roles, permissions);
    }
}
