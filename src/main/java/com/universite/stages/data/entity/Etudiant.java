package com.universite.stages.data.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Etudiant extends Utilisateur {

    private String numeroEtudiant;

    private String filiere;

    @OneToOne(mappedBy = "etudiant", cascade = CascadeType.ALL)
    private Stage stage;

    @ManyToOne
    @JoinColumn(name = "enseignant_id")
    private Enseignant encadrant;
}