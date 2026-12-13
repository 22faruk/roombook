package de.learning.roombook.booking.DTOs;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;

public record CreateBookingRequest(
    @NotBlank String booker,
    @NotNull @Min(1) Integer count,
    @NotNull @FutureOrPresent ZonedDateTime startTime,
    @NotNull ZonedDateTime endTime
) {}
