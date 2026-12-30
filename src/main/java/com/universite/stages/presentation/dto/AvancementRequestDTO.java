package com.universite.stages.presentation.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AvancementRequestDTO {

    @NotNull(message = "Le pourcentage est obligatoire")
    @Min(value = 0,
         message = "Le pourcentage minimum est 0")
    @Max(value = 100,
         message = "Le pourcentage maximum est 100")
    private Integer pourcentage;
}