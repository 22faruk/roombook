package de.learning.roombook.location;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import de.learning.roombook.location.DTOs.LocationFullResponse;
import de.learning.roombook.location.DTOs.LocationResponse;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class LocationService {

    private final LocationRepository locationRepository;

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
}
