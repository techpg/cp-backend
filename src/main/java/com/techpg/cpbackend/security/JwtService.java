package com.techpg.cpbackend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.JwkSet;
import io.jsonwebtoken.security.Jwks;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtParser jwtParser;
    private final String jwksUrl;
    private JwkSet jwkSet;
    private long jwkSetLastFetched = 0;
    private static final long JWKS_CACHE_DURATION_MS = 10 * 60 * 1000; // 10 minutes (matches Supabase cache)

    public JwtService(@Value("${supabase.project-url}") String projectUrl) {
        this.jwksUrl = projectUrl + "/auth/v1/.well-known/jwks.json";
        this.jwtParser = Jwts.parser()
                .keyLocator(header -> {
                    try {
                        // Refresh JWKS if cache expired
                        if (System.currentTimeMillis() - jwkSetLastFetched > JWKS_CACHE_DURATION_MS) {
                            refreshJwkSet();
                        }
                        // Cast to JwsHeader to access JWT-specific header fields like kid
                        JwsHeader jwsHeader = (JwsHeader) header;
                        // Find the key matching the kid in the JWT header
                        return jwkSet.getKeys().stream()
                                .filter(jwk -> jwk.getId().equals(jwsHeader.getKeyId()))
                                .findFirst()
                                .orElseThrow(
                                        () -> new JwtException(
                                                "No matching key found for kid: " + jwsHeader.getKeyId()))
                                .toKey();
                    } catch (Exception e) {
                        throw new JwtException("Failed to locate signing key", e);
                    }
                })
                .build();

        // Initial fetch of JWKS
        refreshJwkSet();
    }

    /**
     * Fetches the latest JWKS from Supabase
     */
    private void refreshJwkSet() {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(jwksUrl))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                this.jwkSet = Jwks.setParser().build().parse(response.body());
                this.jwkSetLastFetched = System.currentTimeMillis();
            } else {
                throw new IOException("Failed to fetch JWKS: HTTP " + response.statusCode());
            }
        } catch (Exception e) {
            // Log error but don't fail - use cached JWKS if available
            System.err.println("Warning: Failed to refresh JWKS: " + e.getMessage());
            if (jwkSet == null) {
                throw new RuntimeException("Failed to initialize JWKS and no cache available", e);
            }
        }
    }

    /**
     * Validates the JWT token and returns the claims if valid
     * Uses JWKS endpoint to automatically handle key rotation
     * 
     * @param token JWT token string
     * @return Claims from the token
     * @throws io.jsonwebtoken.JwtException if token is invalid
     */
    public Claims validateToken(String token) {
        return jwtParser.parseSignedClaims(token).getPayload();
    }

    /**
     * Extracts user ID from JWT claims
     * 
     * @param claims JWT claims
     * @return User ID as UUID
     */
    public UUID extractUserId(Claims claims) {
        String sub = claims.getSubject(); // Supabase stores user ID in 'sub' claim
        return UUID.fromString(sub);
    }

    /**
     * Extracts email from JWT claims
     * 
     * @param claims JWT claims
     * @return User email
     */
    public String extractEmail(Claims claims) {
        return claims.get("email", String.class);
    }

    /**
     * Checks if token is expired
     * 
     * @param claims JWT claims
     * @return true if expired, false otherwise
     */
    public boolean isTokenExpired(Claims claims) {
        return claims.getExpiration().before(new Date());
    }
}
