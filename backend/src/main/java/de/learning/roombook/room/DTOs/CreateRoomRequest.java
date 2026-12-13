package de.learning.roombook.room.DTOs;

import de.learning.roombook.room.Equipment;

public record CreateRoomRequest(
    Long locationId,
    String name,
    String floor,
    Integer capacity,
    Equipment equipment,
    Double powerKw
) {}
