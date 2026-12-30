package com.universite.stages.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LivrableRequestDTO {

    @NotBlank(message = "Deliverable name is required")
    @Size(max = 255, message = "Deliverable name is too long")
    private String nom;

    @NotBlank(message = "Deliverable type is required")
    @Pattern(
        regexp = "PDF|GIT|PREUVE|AUTRE",
        message = "Invalid deliverable type"
    )
    private String type = "AUTRE";

    @NotBlank(message = "Deliverable link is required")
    @Size(max = 255, message = "Deliverable link is too long")
    @Pattern(
        regexp = "^https?://[^\\s/]+[^\\s]*$",
        message = "Link must start with http:// or https://"
    )
    private String lienUrl;
}