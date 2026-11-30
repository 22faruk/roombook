package de.learning.roombook.location;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import de.learning.roombook.location.DTOs.CreateLocationRequest;
import de.learning.roombook.location.DTOs.LocationFullResponse;
import de.learning.roombook.location.DTOs.LocationPatch;
import de.learning.roombook.location.DTOs.LocationResponse;
import de.learning.roombook.location.DTOs.LocationWithRoomsResponse;
import de.learning.roombook.room.Room;
import de.learning.roombook.room.RoomRepository;
import lombok.AllArgsConstructor;

@Service 
@AllArgsConstructor 
public class LocationService {
    
    private final LocationRepository locationRepository;
    private final RoomRepository roomRepository;

    public List<LocationResponse> getLocations()
    {
        return locationRepository.findAll()
        .stream()
        .map(location -> new LocationResponse(location.getId(), location.getName()))
        .toList();
    }

    public LocationFullResponse findById(Long id)
    {
        return locationRepository.findById(id)
            .map(LocationFullResponse::fromEntity)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location with id not found!"));
    }

    public LocationFullResponse create(CreateLocationRequest req)
    {
        Location location = Location.builder()
            .name(req.name())
            .address(req.address())
            .region(req.region())
            .openingHours(req.openingHours())
            .build();
        
        locationRepository.save(location);

        LocationFullResponse locationDTO = LocationFullResponse.fromEntity(location);

        return locationDTO;
    }
    
    public LocationWithRoomsResponse getByLocationId(Long id)
    {
        LocationFullResponse location = findById(id);
        List<Room> rooms = roomRepository.findByLocationId(id);

        LocationWithRoomsResponse resDTO = new LocationWithRoomsResponse(
            location.id(),
            location.name(),
            rooms
                .stream()
                .map(x -> new LocationWithRoomsResponse.RoomResponse(x.getId(), x.getName()))
                .toList()
        );

        return resDTO;
    }

    public LocationFullResponse patchLocation(Long id, LocationPatch reqDTO)
    {
        Location location = locationRepository
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location with id not found!"));
        
        location.setName((reqDTO.name() != null) ? reqDTO.name() : location.getName());
        location.setAddress((reqDTO.address() != null) ? reqDTO.address() : location.getAddress());
        location.setRegion((reqDTO.region() != null) ? reqDTO.region() : location.getRegion());
        location.setOpeningHours((reqDTO.openingHours() != null) ? reqDTO.openingHours() : location.getOpeningHours());

        locationRepository.save(location);

        return LocationFullResponse.fromEntity(location);
    }

    public void deleteLocationById(Long id)
    {
        findById(id); //throws 404 if there is no location with specified id
        if(roomRepository.existsByLocationId(id))
        {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "There are rooms that are part of this location. You need to delete them first.");
        }
        locationRepository.deleteById(id);
        locationRepository.flush();
    }
}
