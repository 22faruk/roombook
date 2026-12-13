package de.learning.roombook.location.DTOs;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import de.learning.roombook.location.OpeningHours;

public record LocationPatch(
    @Pattern(regexp = "(?s).*\\S.*") String name,
    @Pattern(regexp = "(?s).*\\S.*") String address,
    @Pattern(regexp = "(?s).*\\S.*") String region,
    @Valid OpeningHours openingHours
) {
    
}
