package com.universite.stages.data.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Enseignant extends Utilisateur {

    private String departement;

    @OneToMany(mappedBy = "encadrant")
    private List<Etudiant> etudiantsSuivis = new ArrayList<>();
}