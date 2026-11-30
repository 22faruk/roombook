package de.learning.roombook.location.DTOs;

import de.learning.roombook.location.OpeningHours;

public record CreateLocationRequest(
    String name,
    String region,
    String address,
    OpeningHours openingHours
) {
}
