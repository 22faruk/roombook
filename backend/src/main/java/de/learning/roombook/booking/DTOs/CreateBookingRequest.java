package de.learning.roombook.booking.DTOs;

import java.time.ZonedDateTime;

public record CreateBookingRequest(
    String booker,
    Integer count,
    ZonedDateTime startTime,
    ZonedDateTime endTime
) {}
