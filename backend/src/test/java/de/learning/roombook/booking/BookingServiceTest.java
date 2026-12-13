package de.learning.roombook.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import de.learning.roombook.location.OpeningHours;
import de.learning.roombook.booking.DTOs.CreateBookingRequest;
import de.learning.roombook.location.Location;
import de.learning.roombook.room.Room;
import de.learning.roombook.room.RoomRepository;

class BookingServiceTest {

    private final BookingRepository bookings = mock(BookingRepository.class);
    private final RoomRepository rooms = mock(RoomRepository.class);
    private final BookingService service = new BookingService(bookings, rooms);

    // 2099-06-01 is a Monday; the location is open Mo-Fr 07:00-19:00
    private HttpStatus book(int count, String start, String end)
    {
        Room room = Room.builder().id(1L).capacity(8)
            .location(Location.builder().id(1L).name("Nord")
                .openingHours(new OpeningHours(DayOfWeek.MONDAY, DayOfWeek.FRIDAY, LocalTime.of(7, 0), LocalTime.of(19, 0))).build()).build();
        when(rooms.findById(1L)).thenReturn(Optional.of(room));
        when(bookings.save(any())).thenAnswer(call -> call.getArgument(0));
        CreateBookingRequest req = new CreateBookingRequest(
            "anna", count, ZonedDateTime.parse(start), ZonedDateTime.parse(end));
        try {
            service.book(1L, req);
            return HttpStatus.CREATED;
        } catch (ResponseStatusException e) {
            return (HttpStatus) e.getStatusCode();
        }
    }

    @Test
    void acceptsValidBooking()
    {
        assertEquals(HttpStatus.CREATED, book(8, "2099-06-01T07:00+02:00", "2099-06-01T15:00+02:00"));
    }

    @Test
    void rejectsRuleViolations()
    {
        String[][] periods = {
            {"2099-06-01T09:10+02:00", "2099-06-01T10:00+02:00"}, // grid
            {"2099-06-01T10:00+02:00", "2099-06-01T10:00+02:00"}, // empty
            {"2099-06-01T07:00+02:00", "2099-06-01T15:15+02:00"}, // longer than 8 h
            {"2099-06-01T06:45+02:00", "2099-06-01T08:00+02:00"}, // before opening
            {"2099-06-01T18:00+02:00", "2099-06-01T19:15+02:00"}, // after closing
            {"2099-06-06T09:00+02:00", "2099-06-06T10:00+02:00"}, // Saturday
        };
        for (String[] p : periods) {
            assertEquals(HttpStatus.BAD_REQUEST, book(2, p[0], p[1]), p[0] + " - " + p[1]);
        }
        assertEquals(HttpStatus.BAD_REQUEST, book(9, "2099-06-01T09:00+02:00", "2099-06-01T10:00+02:00"));
    }

    @Test
    void cannotCancelTwice()
    {
        when(bookings.findById(5L)).thenReturn(Optional.of(
            Booking.builder().status(BookingStatus.CANCELED).build()));
        assertThrows(ResponseStatusException.class, () -> service.cancel(5L));
    }
}
