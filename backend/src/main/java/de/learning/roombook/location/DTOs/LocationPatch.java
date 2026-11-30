package de.learning.roombook.location.DTOs;

import de.learning.roombook.location.OpeningHours;

public record LocationPatch(
    String name,
    String address,
    String region,
    OpeningHours openingHours
) {
    
}
