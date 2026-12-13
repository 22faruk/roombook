package de.learning.roombook.booking.DTOs;

import java.time.ZonedDateTime;

import de.learning.roombook.booking.Booking;
import de.learning.roombook.booking.BookingStatus;
import de.learning.roombook.room.DTOs.RoomFullResponse;

public record BookingFullResponse(
    Long id,
    String booker,
    Integer count,
    ZonedDateTime startTime,
    ZonedDateTime endTime,
    BookingStatus status,
    RoomFullResponse room
) {
    public static BookingFullResponse fromEntity(Booking booking)
    {
        return new BookingFullResponse(
            booking.getId(),
            booking.getBooker(),
            booking.getCount(),
            booking.getStartTime(),
            booking.getEndTime(),
            booking.getStatus(),
            RoomFullResponse.fromEntity(booking.getRoom())
        );
    }
}
