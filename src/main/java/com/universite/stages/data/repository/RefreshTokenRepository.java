package com.universite.stages.data.repository;

import com.universite.stages.data.entity.RefreshToken;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {


    // Rechercher un jeton par son empreinte
    Optional<RefreshToken> findByTokenHash(
            String tokenHash
    );


    // Rechercher et verrouiller le jeton
    // pendant une opération de rotation
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM RefreshToken r
        WHERE r.tokenHash = :tokenHash
    """)
    Optional<RefreshToken> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );


    // Récupérer les jetons non révoqués
    // appartenant à la même famille
    List<RefreshToken> findByFamilyIdAndRevokedAtIsNull(
            String familyId
    );


    // Récupérer les jetons non révoqués
    // d'un utilisateur
    List<RefreshToken>
        findByUtilisateur_IdAndRevokedAtIsNull(
            Long utilisateurId
        );
}