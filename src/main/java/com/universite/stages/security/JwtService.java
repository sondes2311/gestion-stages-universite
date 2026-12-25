package com.universite.stages.security;

import com.universite.stages.data.entity.Utilisateur;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;

import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;

    @Value("${app.jwt.issuer}")
    private String issuer;

    @Value("${app.jwt.audience}")
    private String audience;

    @Value("${app.jwt.access-token-duration}")
    private long accessTokenDuration;


    // Generate a JWT access token
    public String generateAccessToken(Utilisateur utilisateur) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer(issuer)

                .audience(List.of(audience))

                .issuedAt(now)

                .expiresAt(
                        now.plusSeconds(accessTokenDuration)
                )

                .subject(utilisateur.getEmail())

                .id(UUID.randomUUID().toString())

                .claim("userId", utilisateur.getId())

                .claim(
                        "roles",
                        List.of(utilisateur.getRole().name())
                )

                .build();


        JwsHeader header = JwsHeader
                .with(SignatureAlgorithm.RS256)
                .type("JWT")
                .build();


        Jwt jwt = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        );

        return jwt.getTokenValue();
    }


    // Get the token validity duration in seconds
    public long getAccessTokenDuration() {

        return accessTokenDuration;
    }
}
