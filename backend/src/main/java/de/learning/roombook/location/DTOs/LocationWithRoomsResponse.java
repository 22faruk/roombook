package de.learning.roombook.location.DTOs;

import java.util.List;

import de.learning.roombook.room.Room;

public record LocationWithRoomsResponse(
    Long id,
    String name,
    List<Room> rooms
) {
}
