package com.universite.stages.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Future;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReunionRequestDTO {

    @NotBlank(message = "Le titre de la reunion est obligatoire")
    @Size(max = 255, message = "Le titre est trop long")
    private String titre;

    @NotNull(message = "La date et l'heure sont obligatoires")
    @Future(message = "La date de la reunion doit etre dans le futur")
    private LocalDateTime dateHeure;
}