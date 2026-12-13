package de.learning.roombook.room;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import de.learning.roombook.booking.BookingRepository;
import de.learning.roombook.location.Location;
import de.learning.roombook.location.LocationRepository;
import de.learning.roombook.room.DTOs.CreateRoomRequest;
import de.learning.roombook.room.DTOs.RoomFullResponse;
import de.learning.roombook.room.DTOs.RoomPatch;
import de.learning.roombook.room.DTOs.RoomResponse;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class RoomService {
    private final RoomRepository roomRepository;
    private final LocationRepository locationRepository;
    private final BookingRepository bookingRepository;

    public List<RoomResponse> getRooms()
    {
        return roomRepository.findAll()
                .stream()
                .map(room -> new RoomResponse(room.getId(), room.getName()))
                .toList();
    }

    public RoomFullResponse getRoom(Long id)
    {
        return RoomFullResponse.fromEntity(findRoom(id));
    }

    public RoomFullResponse create(CreateRoomRequest req)
    {
        Location location = locationRepository
            .findById(req.locationId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location with id not found!"));

        Room room = Room.builder()
            .name(req.name())
            .floor(req.floor())
            .capacity(req.capacity())
            .equipment(req.equipment())
            .powerKw(req.powerKw())
            .location(location)
            .build();

        return RoomFullResponse.fromEntity(roomRepository.save(room));
    }

    public RoomFullResponse patchRoom(Long id, RoomPatch req)
    {
        Room room = findRoom(id);

        room.setName((req.name() != null) ? req.name() : room.getName());
        room.setFloor((req.floor() != null) ? req.floor() : room.getFloor());
        room.setCapacity((req.capacity() != null) ? req.capacity() : room.getCapacity());
        room.setEquipment((req.equipment() != null) ? req.equipment() : room.getEquipment());
        room.setPowerKw((req.powerKw() != null) ? req.powerKw() : room.getPowerKw());

        return RoomFullResponse.fromEntity(roomRepository.save(room));
    }

    public void deleteRoomById(Long id)
    {
        Room room = findRoom(id);
        if(bookingRepository.existsByRoomId(id))
        {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "There are bookings for this room. It cannot be deleted.");
        }
        roomRepository.delete(room);
    }

    private Room findRoom(Long id)
    {
        return roomRepository
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Could not find Room with provided id"));
    }
}
