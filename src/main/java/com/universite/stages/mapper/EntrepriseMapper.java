package com.universite.stages.mapper;

import org.springframework.stereotype.Component;

import com.universite.stages.data.entity.Entreprise;
import com.universite.stages.presentation.dto.EntrepriseDTO;
import com.universite.stages.presentation.dto.EntrepriseRequestDTO;

@Component
public class EntrepriseMapper {

    // Entité vers DTO de réponse
    public EntrepriseDTO toDTO(Entreprise entreprise) {

        if (entreprise == null) {
            return null;
        }

        return EntrepriseDTO.builder()
                .id(entreprise.getId())
                .nom(entreprise.getNom())
                .adresse(entreprise.getAdresse())
                .secteur(entreprise.getSecteur())
                .image(entreprise.getImage())
                .build();
    }

    // DTO de requête vers nouvelle entité
    public Entreprise toEntity(EntrepriseRequestDTO dto) {

        if (dto == null) {
            return null;
        }

        Entreprise entreprise = new Entreprise();

        updateEntity(entreprise, dto);

        return entreprise;
    }

    // Modification d'une entité existante
  public void updateEntity(
        Entreprise entreprise,
        EntrepriseRequestDTO dto) {

    verifierImage(dto.getImage());

    entreprise.setNom(dto.getNom());
    entreprise.setAdresse(dto.getAdresse());
    entreprise.setSecteur(dto.getSecteur());

    if (dto.getImage() != null) {

        entreprise.setImage(dto.getImage());
    }
}
    private void verifierImage(String image) {

    if (image == null) {
        return;
    }

    if (!image.matches(
            "^data:image/(png|jpeg|webp);base64,[A-Za-z0-9+/]+={0,2}$")) {

        throw new IllegalArgumentException(
                "Format d'image non autorisé."
        );
    }

    byte[] bytes;

    try {

        bytes = java.util.Base64.getDecoder()
                .decode(image.substring(image.indexOf(',') + 1));

    } catch (IllegalArgumentException e) {

        throw new IllegalArgumentException(
                "Image Base64 invalide."
        );
    }

    if (bytes.length > 1024 * 1024) {

        throw new IllegalArgumentException(
                "L'image ne doit pas dépasser 1 Mo."
        );
    }

    boolean png = bytes.length >= 8
            && (bytes[0] & 0xFF) == 0x89
            && bytes[1] == 0x50
            && bytes[2] == 0x4E
            && bytes[3] == 0x47
            && bytes[4] == 0x0D
            && bytes[5] == 0x0A
            && bytes[6] == 0x1A
            && bytes[7] == 0x0A;

    boolean jpeg = bytes.length >= 3
            && (bytes[0] & 0xFF) == 0xFF
            && (bytes[1] & 0xFF) == 0xD8
            && (bytes[2] & 0xFF) == 0xFF;

    boolean webp = bytes.length >= 12
            && bytes[0] == 'R'
            && bytes[1] == 'I'
            && bytes[2] == 'F'
            && bytes[3] == 'F'
            && bytes[8] == 'W'
            && bytes[9] == 'E'
            && bytes[10] == 'B'
            && bytes[11] == 'P';

    boolean formatValide =
            (image.startsWith("data:image/png;") && png)
            || (image.startsWith("data:image/jpeg;") && jpeg)
            || (image.startsWith("data:image/webp;") && webp);

    if (!formatValide) {

        throw new IllegalArgumentException(
                "Le contenu de l'image ne correspond pas à son format."
        );
    }
}
}