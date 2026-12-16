package com.universite.stages.data.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    private String adresse;

    private String secteur;

    @Column(columnDefinition = "TEXT")
    private String image;

    @OneToMany(mappedBy = "entreprise")
    private List<Stage> stages = new ArrayList<>();
}