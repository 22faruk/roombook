package de.learning.roombook.location;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import de.learning.roombook.room.Room;
import de.learning.roombook.room.RoomRepository;

@WebMvcTest(LocationController.class)
@Import(LocationService.class)
class LocationControllerTest {

    private static final String URL = "/api/v1/locations";

    private static final String ZENTRALE_JSON = """
        {
          "id": 1,
          "name": "Zentrale",
          "address": "Hafenstr. 1",
          "region": "Nord",
          "openingHours": {"fromDay": "MONDAY", "toDay": "FRIDAY", "fromTime": "07:00:00", "toTime": "19:00:00"}
        }
        """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LocationRepository locationRepository;

    @MockitoBean
    private RoomRepository roomRepository;

    @Test
    void getLocations_returnsIdAndName() throws Exception {
        when(locationRepository.findAll()).thenReturn(List.of(
            zentrale(),
            Location.builder().id(2L).name("Werk Süd").build()));

        mockMvc.perform(get(URL))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                [{"id": 1, "name": "Zentrale"}, {"id": 2, "name": "Werk Süd"}]
                """, JsonCompareMode.STRICT));
    }

    @Test
    void getLocations_withoutData_returnsEmptyList() throws Exception {
        mockMvc.perform(get(URL))
            .andExpect(status().isOk())
            .andExpect(content().json("[]", JsonCompareMode.STRICT));
    }

    @Test
    void getLocationById_returnsAllProperties() throws Exception {
        when(locationRepository.findById(1L)).thenReturn(Optional.of(zentrale()));

        mockMvc.perform(get(URL + "/1"))
            .andExpect(status().isOk())
            .andExpect(content().json(ZENTRALE_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void getLocationById_unknownId_returns404() throws Exception {
        mockMvc.perform(get(URL + "/999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void createLocation_returns201WithLocationHeader() throws Exception {
        when(locationRepository.save(any(Location.class))).thenAnswer(invocation -> {
            Location saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        mockMvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Zentrale",
                      "address": "Hafenstr. 1",
                      "region": "Nord",
                      "openingHours": {"fromDay": "MONDAY", "toDay": "FRIDAY", "fromTime": "07:00", "toTime": "19:00"}
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", URL + "/1"))
            .andExpect(content().json(ZENTRALE_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void getRooms_returnsLocationWithRooms() throws Exception {
        when(locationRepository.findById(1L)).thenReturn(Optional.of(zentrale()));
        when(roomRepository.findByLocationId(1L)).thenReturn(List.of(
            Room.builder().id(10L).name("Elbe").build()));

        mockMvc.perform(get(URL + "/1/rooms"))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                {"id": 1, "name": "Zentrale", "rooms": [{"id": 10, "name": "Elbe"}]}
                """, JsonCompareMode.STRICT));
    }

    @Test
    void getRooms_locationWithoutRooms_returnsEmptyList() throws Exception {
        when(locationRepository.findById(1L)).thenReturn(Optional.of(zentrale()));

        mockMvc.perform(get(URL + "/1/rooms"))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                {"id": 1, "name": "Zentrale", "rooms": []}
                """, JsonCompareMode.STRICT));
    }

    @Test
    void getRooms_unknownLocation_returns404() throws Exception {
        mockMvc.perform(get(URL + "/999/rooms"))
            .andExpect(status().isNotFound());
    }

    @Test
    void patchLocation_changesOnlyGivenAttributes() throws Exception {
        when(locationRepository.findById(1L)).thenReturn(Optional.of(zentrale()));

        mockMvc.perform(patch(URL + "/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name": "Hauptsitz"}
                    """))
            .andExpect(status().isOk())
            .andExpect(content().json(
                ZENTRALE_JSON.replace("Zentrale", "Hauptsitz"), JsonCompareMode.STRICT));
    }

    @Test
    void patchLocation_unknownId_returns404() throws Exception {
        mockMvc.perform(patch(URL + "/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isNotFound());

        verify(locationRepository, never()).save(any());
    }

    @Test
    void deleteLocation_returns204() throws Exception {
        when(locationRepository.findById(1L)).thenReturn(Optional.of(zentrale()));

        mockMvc.perform(delete(URL + "/1"))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

        verify(locationRepository).deleteById(1L);
    }

    @Test
    void deleteLocation_unknownId_returns404() throws Exception {
        mockMvc.perform(delete(URL + "/999"))
            .andExpect(status().isNotFound());

        verify(locationRepository, never()).deleteById(any());
    }

    @Test
    void deleteLocation_withRooms_returns409() throws Exception {
        when(locationRepository.findById(1L)).thenReturn(Optional.of(zentrale()));
        when(roomRepository.existsByLocationId(1L)).thenReturn(true);

        mockMvc.perform(delete(URL + "/1"))
            .andExpect(status().isConflict());

        verify(locationRepository, never()).deleteById(any());
    }

    @Test
    void createLocation_invalidFields_returns400() throws Exception {
        for (String body : List.of(
                "{}",
                "{\"name\": \"N\", \"address\": \"A\", \"region\": \"Nord\"}",
                "{\"name\": \" \", \"address\": \"A\", \"region\": \"Nord\"}",
                "{\"name\": \"N\", \"address\": \"A\", \"region\": \"Nord\", \"openingHours\": {\"fromDay\": \"MONDAY\"}}")) {
            mockMvc.perform(post(URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
                .andExpect(status().isBadRequest());
        }

        verify(locationRepository, never()).save(any());
    }

    @Test
    void patchLocation_blankName_returns400() throws Exception {
        mockMvc.perform(patch(URL + "/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"\"}"))
            .andExpect(status().isBadRequest());

        verify(locationRepository, never()).save(any());
    }

    private static Location zentrale() {
        return Location.builder()
            .id(1L)
            .name("Zentrale")
            .address("Hafenstr. 1")
            .region("Nord")
            .openingHours(new OpeningHours(DayOfWeek.MONDAY, DayOfWeek.FRIDAY, LocalTime.of(7, 0), LocalTime.of(19, 0)))
            .build();
    }
}
