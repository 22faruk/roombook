package de.learning.roombook.location.DTOs;

import java.util.List;


public record LocationWithRoomsResponse(
    Long id,
    String name,
    List<RoomResponse> rooms
) {
    public static record RoomResponse(
        Long id,
        String name
    ) {}
}
