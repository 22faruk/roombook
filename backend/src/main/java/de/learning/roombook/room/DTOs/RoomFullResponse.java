package de.learning.roombook.room.DTOs;

import de.learning.roombook.location.DTOs.LocationResponse;
import de.learning.roombook.room.Equipment;
import de.learning.roombook.room.Room;

public record RoomFullResponse (
    Long id,
    String name,
    String floor,
    Integer capacity,
    Equipment equipment,
    Double powerKw,
    LocationResponse location
) {
    public static RoomFullResponse fromEntity(Room room)
    {
        return new RoomFullResponse(
            room.getId(),
            room.getName(),
            room.getFloor(),
            room.getCapacity(),
            room.getEquipment(),
            room.getPowerKw(),
            new LocationResponse(room.getLocation().getId(), room.getLocation().getName())
        );
    }
}
