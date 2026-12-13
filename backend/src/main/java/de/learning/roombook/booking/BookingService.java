package de.learning.roombook.booking;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import de.learning.roombook.booking.DTOs.BookingFullResponse;
import de.learning.roombook.booking.DTOs.BookingResponse;
import de.learning.roombook.booking.DTOs.CreateBookingRequest;
import de.learning.roombook.location.OpeningHours;
import de.learning.roombook.room.Room;
import de.learning.roombook.room.RoomRepository;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class BookingService {
    private static final ZoneId ZONE = ZoneId.of("Europe/Berlin");
    private static final OpeningHours DEFAULT_HOURS =
        new OpeningHours(DayOfWeek.MONDAY, DayOfWeek.FRIDAY, LocalTime.of(7, 0), LocalTime.of(19, 0));

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    public List<BookingResponse> getBookings()
    {
        return bookingRepository.findAll()
            .stream()
            .map(b -> new BookingResponse(b.getId(), b.getStartTime(), b.getEndTime()))
            .toList();
    }

    public BookingFullResponse getBooking(Long id)
    {
        return BookingFullResponse.fromEntity(findBooking(id));
    }

    public BookingFullResponse book(Long roomId, CreateBookingRequest req)
    {
        Room room = roomRepository
            .findById(roomId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Could not find Room with provided id"));

        validate(room, req);

        if(bookingRepository.existsByRoomIdAndStatusAndStartTimeBeforeAndEndTimeAfter(
                roomId, BookingStatus.CONFIRMED, req.endTime(), req.startTime()))
        {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The room is already booked in this period.");
        }

        Booking booking = Booking.builder()
            .booker(req.booker())
            .count(req.count())
            .startTime(req.startTime())
            .endTime(req.endTime())
            .status(BookingStatus.CONFIRMED)
            .room(room)
            .build();

        return BookingFullResponse.fromEntity(bookingRepository.save(booking));
    }

    public BookingFullResponse cancel(Long id)
    {
        Booking booking = findBooking(id);
        if(booking.getStatus() == BookingStatus.CANCELED)
        {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking is already cancelled.");
        }
        if(!booking.getStartTime().isAfter(ZonedDateTime.now()))
        {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking has already started.");
        }
        booking.setStatus(BookingStatus.CANCELED);
        return BookingFullResponse.fromEntity(bookingRepository.save(booking));
    }

    private Booking findBooking(Long id)
    {
        return bookingRepository
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Could not find Booking with provided id"));
    }

    private void validate(Room room, CreateBookingRequest req)
    {
        require(req.booker() != null && !req.booker().isBlank(), "booker is required");
        require(req.startTime() != null && req.endTime() != null, "startTime and endTime are required");
        require(req.count() != null && req.count() >= 1 && req.count() <= room.getCapacity(),
            "count must be between 1 and the room capacity");

        ZonedDateTime start = req.startTime().withZoneSameInstant(ZONE);
        ZonedDateTime end = req.endTime().withZoneSameInstant(ZONE);

        require(onGrid(start) && onGrid(end), "times must be on a 15 minute grid");
        require(end.isAfter(start), "endTime must be after startTime");
        require(Duration.between(start, end).compareTo(Duration.ofHours(8)) <= 0, "a booking may last at most 8 hours");
        require(!start.isBefore(ZonedDateTime.now()), "startTime is in the past");
        require(start.toLocalDate().equals(end.toLocalDate()), "a booking must start and end on the same day");

        OpeningHours hours = room.getLocation().getOpeningHours();
        if(hours == null)
        {
            hours = DEFAULT_HOURS;
        }
        require(start.getDayOfWeek().compareTo(hours.getFromDay()) >= 0
                && start.getDayOfWeek().compareTo(hours.getToDay()) <= 0
                && !start.toLocalTime().isBefore(hours.getFromTime())
                && !end.toLocalTime().isAfter(hours.getToTime()),
            "booking is outside the opening hours");
    }

    private static boolean onGrid(ZonedDateTime time)
    {
        return time.getMinute() % 15 == 0 && time.getSecond() == 0 && time.getNano() == 0;
    }

    private static void require(boolean condition, String message)
    {
        if(!condition)
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }
}
