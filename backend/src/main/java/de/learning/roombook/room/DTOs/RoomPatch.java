package de.learning.roombook.room.DTOs;

import de.learning.roombook.room.Equipment;

public record RoomPatch(
    String name,
    String floor,
    Integer capacity,
    Equipment equipment,
    Double powerKw
) {}
