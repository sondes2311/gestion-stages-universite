package com.universite.stages.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ObservationRequestDTO {

    @NotBlank(message = "Le contenu de l'observation est obligatoire")
    @Size(max = 255, message = "L'observation ne doit pas dépasser 255 caractères")
    private String contenu;
}