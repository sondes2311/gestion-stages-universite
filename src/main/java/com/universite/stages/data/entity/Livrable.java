package com.universite.stages.data.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "livrables")
public class Livrable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Column(name = "type_livrable")
    private String type; // PDF, GIT, PREUVE, AUTRE

    @Column(name = "lien_url", length = 1000)
    private String lienUrl;

    @Column(name = "date_depot")
    private LocalDate dateDepot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id")
    private Stage stage;
}