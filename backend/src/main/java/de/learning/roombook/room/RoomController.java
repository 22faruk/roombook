package de.learning.roombook.room;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import de.learning.roombook.booking.BookingService;
import de.learning.roombook.booking.DTOs.BookingFullResponse;
import de.learning.roombook.booking.DTOs.CreateBookingRequest;
import de.learning.roombook.room.DTOs.CreateRoomRequest;
import de.learning.roombook.room.DTOs.RoomFullResponse;
import de.learning.roombook.room.DTOs.RoomPatch;
import de.learning.roombook.room.DTOs.RoomResponse;
import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
@RequestMapping("rooms")
public class RoomController {
    private final RoomService roomService;
    private final BookingService bookingService;

    @GetMapping
    public ResponseEntity<List<RoomResponse>> getRooms()
    {
        return ResponseEntity.ok(roomService.getRooms());
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<RoomFullResponse> getRoom(@PathVariable Long roomId)
    {
        return ResponseEntity.ok(roomService.getRoom(roomId));
    }

    @PostMapping
    public ResponseEntity<RoomFullResponse> createRoom(@Valid @RequestBody CreateRoomRequest req)
    {
        RoomFullResponse res = roomService.create(req);

        return ResponseEntity
            .created(URI.create("/api/v1/rooms/" + res.id()))
            .body(res);
    }

    @PostMapping("/{roomId}")
    public ResponseEntity<BookingFullResponse> bookRoom(@PathVariable Long roomId, @Valid @RequestBody CreateBookingRequest req)
    {
        BookingFullResponse res = bookingService.book(roomId, req);

        return ResponseEntity
            .created(URI.create("/api/v1/bookings/" + res.id()))
            .body(res);
    }

    @PatchMapping("/{roomId}")
    public ResponseEntity<RoomFullResponse> updateRoom(@PathVariable Long roomId, @Valid @RequestBody RoomPatch req)
    {
        return ResponseEntity.ok(roomService.patchRoom(roomId, req));
    }

    @DeleteMapping("/{roomId}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long roomId)
    {
        roomService.deleteRoomById(roomId);
        return ResponseEntity.noContent().build();
    }
}
