package de.learning.roombook.location.DTOs;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import de.learning.roombook.location.OpeningHours;

public record CreateLocationRequest(
    @NotBlank String name,
    @NotBlank String region,
    @NotBlank String address,
    @NotNull @Valid OpeningHours openingHours
) {
}
