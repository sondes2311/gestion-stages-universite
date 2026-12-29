package com.universite.stages.presentation.dto;

import com.universite.stages.data.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EtudiantDTO {

    private Long id;

    private String nom;

    private String prenom;

    private String email;

    private Role role;

    private boolean actif;

    private String numeroEtudiant;

    private String filiere;

    private Long encadrantId;

    private String encadrantNom;

    private String encadrantPrenom;

    private Long stageId;
}