package com.universite.stages.data.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Livrable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    private String lienUrl;

    private LocalDate dateDepot;

    @ManyToOne
    @JoinColumn(name = "stage_id")
    private Stage stage;
}