package com.universite.stages.data.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.Instant;

@Entity
@Table(
    name = "refresh_tokens",
    indexes = {
        @Index(
            name = "idx_refresh_family",
            columnList = "family_id"
        ),
        @Index(
            name = "idx_refresh_utilisateur",
            columnList = "utilisateur_id"
        ),
        @Index(
            name = "idx_refresh_expiration",
            columnList = "expires_at"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // Empreinte SHA-256 du Refresh Token
    @Column(
        name = "token_hash",
        nullable = false,
        unique = true,
        length = 64,
        updatable = false
    )
    private String tokenHash;


    // Identifiant commun aux jetons issus
    // de la même connexion
    @Column(
        name = "family_id",
        nullable = false,
        length = 36,
        updatable = false
    )
    private String familyId;


    // Date de création
    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private Instant createdAt;


    // Date d'expiration
    @Column(
        name = "expires_at",
        nullable = false
    )
    private Instant expiresAt;


    // Null si le jeton n'est pas révoqué
    @Column(name = "revoked_at")
    private Instant revokedAt;


    // Utilisateur propriétaire du jeton
    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "utilisateur_id",
        nullable = false,
        updatable = false
    )
    private Utilisateur utilisateur;


    // Vérifier si le jeton a expiré
    public boolean isExpired() {

        return !Instant.now().isBefore(expiresAt);
    }


    // Vérifier si le jeton est révoqué
    public boolean isRevoked() {

        return revokedAt != null;
    }


    // Vérifier si le jeton est encore utilisable
    public boolean isActive() {

        return !isExpired() && !isRevoked();
    }


    // Révoquer le jeton
    public void revoke() {

        if (revokedAt == null) {
            revokedAt = Instant.now();
        }
    }
}