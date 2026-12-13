package de.learning.roombook.room.DTOs;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import de.learning.roombook.room.Equipment;

public record RoomPatch(
    @Pattern(regexp = "(?s).*\\S.*") String name,
    @Pattern(regexp = "(?s).*\\S.*") String floor,
    @Min(1) Integer capacity,
    Equipment equipment,
    @Positive Double powerKw
) {}
