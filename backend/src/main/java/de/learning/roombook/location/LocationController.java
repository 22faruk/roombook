package de.learning.roombook.location;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import de.learning.roombook.location.DTOs.LocationFullResponse;
import de.learning.roombook.location.DTOs.LocationResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @GetMapping
    public ResponseEntity<List<LocationResponse>> getLocations()
    {
        List<LocationResponse> locations = locationService.getLocations();
        return ResponseEntity.ok(locations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LocationFullResponse> getLocationById(@PathVariable Long id)
    {
        LocationFullResponse location = locationService.findById(id);

        return ResponseEntity.ok(location);
    }
}
