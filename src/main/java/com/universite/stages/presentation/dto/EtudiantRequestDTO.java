package com.universite.stages.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EtudiantRequestDTO {

    @NotBlank(message = "Last name is required")
    private String nom;

    @NotBlank(message = "First name is required")
    private String prenom;

    @NotBlank(message = "Email is required")
    @Email(message = "Email address is invalid")
    private String email;

    @Size(min = 8, max = 72,
          message = "Password must be between 8 and 72 characters")
    private String motDePasse;

    @NotBlank(message = "Student number is required")
    private String numeroEtudiant;

    @NotBlank(message = "Field of study is required")
    private String filiere;
}
