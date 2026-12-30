package com.universite.stages.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EntrepriseRequestDTO {

    @NotBlank(message = "Company name is required.")
    @Size(max = 255)
    private String nom;

    @NotBlank(message = "Address is required.")
    @Size(max = 255)
    private String adresse;

    @NotBlank(message = "Sector is required.")
    @Size(max = 255)
    private String secteur;

    @Size(
        max = 1398127,
        message = "Image must not exceed 1 MB."
    )
    @Pattern(
        regexp = "^data:image/(png|jpeg|webp);base64,[A-Za-z0-9+/]+={0,2}$",
        message = "Image format is invalid."
    )
    private String image;
}
