package de.learning.roombook.booking;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import de.learning.roombook.booking.DTOs.BookingFullResponse;
import de.learning.roombook.booking.DTOs.BookingResponse;
import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
@RequestMapping("bookings")
public class BookingController {
    private final BookingService bookingService;

    @GetMapping
    public ResponseEntity<List<BookingResponse>> getBookings()
    {
        return ResponseEntity.ok(bookingService.getBookings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingFullResponse> getBooking(@PathVariable Long id)
    {
        return ResponseEntity.ok(bookingService.getBooking(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<BookingFullResponse> cancelBooking(@PathVariable Long id)
    {
        return ResponseEntity.ok(bookingService.cancel(id));
    }
}
