package com.universite.stages.presentation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AffectationRequestDTO {

    @NotNull(message = "Teacher identifier is required")
    @Positive(message = "Identifier must be positive")
    private Long enseignantId;
}
