package de.learning.roombook.booking.DTOs;

import java.time.ZonedDateTime;

public record BookingResponse(
    Long id,
    ZonedDateTime startTime,
    ZonedDateTime endTime
) {}
