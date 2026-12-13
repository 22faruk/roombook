package de.learning.roombook.room.DTOs;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import de.learning.roombook.room.Equipment;

public record CreateRoomRequest(
    @NotNull Long locationId,
    @NotBlank String name,
    @NotBlank String floor,
    @NotNull @Min(1) Integer capacity,
    Equipment equipment,
    @NotNull @Positive Double powerKw
) {}
