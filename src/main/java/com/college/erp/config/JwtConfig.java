package com.college.erp.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import java.util.Base64;

@Configuration
public class JwtConfig {

    @Bean
    public SecretKey jwtSecretKey(
            @Value("${app.jwt.secret}") String secret) {

        byte[] keyBytes =
                Base64.getDecoder().decode(secret);

        if (keyBytes.length < 32) {

            throw new IllegalArgumentException(
                    "JWT secret must be at least 32 bytes"
            );
        }

        return new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );
    }

    // JWT GENERATION
    @Bean
    public JwtEncoder jwtEncoder(
            SecretKey jwtSecretKey) {

        return new NimbusJwtEncoder(
                new ImmutableSecret<>(jwtSecretKey)
        );
    }

    // JWT VALIDATION
    @Bean
    public JwtDecoder jwtDecoder(

            SecretKey jwtSecretKey,

            @Value("${app.jwt.issuer}")
            String issuer,

            @Value("${app.jwt.audience}")
            String audience) {

        NimbusJwtDecoder decoder =
                NimbusJwtDecoder
                        .withSecretKey(jwtSecretKey)
                        .macAlgorithm(MacAlgorithm.HS256)
                        .build();

        OAuth2TokenValidator<Jwt> issuerValidator =
                JwtValidators.createDefaultWithIssuer(
                        issuer
                );

        OAuth2TokenValidator<Jwt> audienceValidator =
                new JwtClaimValidator<java.util.List<String>>(
                        JwtClaimNames.AUD,
                        audiences ->
                                audiences != null
                                        && audiences.contains(audience)
                );

        OAuth2TokenValidator<Jwt> expirationRequired =
                new JwtClaimValidator<java.time.Instant>(
                        JwtClaimNames.EXP,
                        expiration -> expiration != null
                );

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        issuerValidator,
                        audienceValidator,
                        expirationRequired
                )
        );

        return decoder;
    }
}