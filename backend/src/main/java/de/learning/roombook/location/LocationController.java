package de.learning.roombook.location;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import de.learning.roombook.location.DTOs.CreateLocationRequest;
import de.learning.roombook.location.DTOs.LocationFullResponse;
import de.learning.roombook.location.DTOs.LocationPatch;
import de.learning.roombook.location.DTOs.LocationResponse;
import de.learning.roombook.location.DTOs.LocationWithRoomsResponse;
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

    @PostMapping
    public ResponseEntity<LocationFullResponse> createLocation(@RequestBody CreateLocationRequest req)
    {
        LocationFullResponse resDTO = locationService.create(req);

        return ResponseEntity
            .created(URI.create("/api/v1/locations/" + resDTO.id()))
            .body(resDTO);
    }

    @GetMapping("/{id}/rooms")
    public ResponseEntity<LocationWithRoomsResponse> getRoomsByLocationId(@PathVariable Long id)
    {
        LocationWithRoomsResponse resDTO = locationService.getByLocationId(id);

        return ResponseEntity.ok(resDTO);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<LocationFullResponse> updateLocation(@PathVariable Long id, @RequestBody LocationPatch reqDTO)
    {
        return ResponseEntity.ok(locationService.patchLocation(id, reqDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLocation(@PathVariable Long id)
    {
        locationService.deleteLocationById(id);
        return ResponseEntity.noContent().build();
    }
}
