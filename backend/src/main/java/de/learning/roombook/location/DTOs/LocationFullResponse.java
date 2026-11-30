package de.learning.roombook.location.DTOs;

import de.learning.roombook.location.Location;
import de.learning.roombook.location.OpeningHours;

public record LocationFullResponse(
    Long id,
    String name,
    String address,
    String region,
    OpeningHours openingHours
) {
    public static LocationFullResponse fromEntity(Location location)
    {
        return new LocationFullResponse(
            location.getId(),
            location.getName(),
            location.getAddress(),
            location.getRegion(),
            location.getOpeningHours()
        );
    }
}
