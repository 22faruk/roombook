package de.learning.roombook.location;

import java.util.List;

import org.springframework.stereotype.Service;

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
}
