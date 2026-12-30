package com.universite.stages.presentation.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StageRequestDTO {

    @NotBlank(message = "Subject is required")
    @Size(max = 255, message = "Subject is too long")
    private String sujet;

    @NotNull(message = "Start date is required")
    private LocalDate dateDebut;

    @NotNull(message = "End date is required")
    private LocalDate dateFin;

    @NotNull(message = "Student is required")
    @Positive(message = "Student identifier must be positive")
    private Long etudiantId;

    @NotNull(message = "Company is required")
    @Positive(message = "Company identifier must be positive")
    private Long entrepriseId;

    @AssertTrue(message = "End date must be after start date")
    public boolean isDatesValides() {

        if (dateDebut == null || dateFin == null) {
            return true;
        }

        return dateFin.isAfter(dateDebut);
    }
}
