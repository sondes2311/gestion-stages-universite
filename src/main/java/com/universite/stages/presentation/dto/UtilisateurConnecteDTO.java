package com.universite.stages.presentation.dto;

import com.universite.stages.data.entity.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UtilisateurConnecteDTO {

    private Long id;

    private String nom;

    private String prenom;

    private String email;

    private Role role;
}