package com.college.erp.security;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.jwt.*;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;

    private final String issuer;
    private final String audience;
    private final long expiration;

    public JwtService(

            JwtEncoder jwtEncoder,

            JwtDecoder jwtDecoder,

            @Value("${app.jwt.issuer}")
            String issuer,

            @Value("${app.jwt.audience}")
            String audience,

            @Value("${app.jwt.access-token-expiration}")
            long expiration) {

        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;

        this.issuer = issuer;
        this.audience = audience;
        this.expiration = expiration;
    }

    // GENERATE ACCESS TOKEN
    public String generateToken(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof
                org.springframework.security.authentication
                        .AnonymousAuthenticationToken) {

            throw new IllegalArgumentException(
                    "Valid authentication is required"
            );
        }

        Instant now = Instant.now();

        List<String> roles =
                authentication.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .filter(role ->
                                role.startsWith("ROLE_"))
                        .map(role -> role.substring(5))
                        .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer(issuer)

                .subject(authentication.getName())

                .audience(List.of(audience))

                .issuedAt(now)

                .expiresAt(
                        now.plusSeconds(expiration)
                )

                .id(UUID.randomUUID().toString())

                .claim("roles", roles)

                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(
                        header,
                        claims
                )
        ).getTokenValue();
    }

    // VALIDATE AND DECODE TOKEN
    public Jwt validateToken(String token) {

        return jwtDecoder.decode(token);
    }

    public long getExpiration() {

        return expiration;
    }
}