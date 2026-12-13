package de.learning.roombook.room;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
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
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import de.learning.roombook.location.OpeningHours;
import de.learning.roombook.booking.Booking;
import de.learning.roombook.booking.BookingRepository;
import de.learning.roombook.booking.BookingService;
import de.learning.roombook.booking.BookingStatus;
import de.learning.roombook.location.Location;
import de.learning.roombook.location.LocationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RoomController.class)
@Import({RoomService.class, BookingService.class})
class RoomControllerTest {

    private static final String URL = "/api/v1/rooms";

    private static final String ELBE_JSON = """
        {
          "id": 1,
          "name": "Elbe",
          "floor": "EG",
          "capacity": 8,
          "equipment": "BEAMER",
          "powerKw": 1.5,
          "location": {"id": 1, "name": "Zentrale"}
        }
        """;

    private static final String BOOKING_REQUEST = """
        {"booker": "anna", "count": 5, "startTime": "2099-06-01T07:00:00Z", "endTime": "2099-06-01T08:00:00Z"}
        """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoomRepository roomRepository;

    @MockitoBean
    private LocationRepository locationRepository;

    @MockitoBean
    private BookingRepository bookingRepository;

    @Test
    void getRooms_returnsIdAndName() throws Exception {
        when(roomRepository.findAll()).thenReturn(List.of(elbe()));

        mockMvc.perform(get(URL))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                [{"id": 1, "name": "Elbe"}]
                """, JsonCompareMode.STRICT));
    }

    @Test
    void getRoom_returnsAllProperties() throws Exception {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(elbe()));

        mockMvc.perform(get(URL + "/1"))
            .andExpect(status().isOk())
            .andExpect(content().json(ELBE_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void getRoom_unknownId_returns404() throws Exception {
        mockMvc.perform(get(URL + "/999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void createRoom_returns201WithLocationHeader() throws Exception {
        when(locationRepository.findById(1L)).thenReturn(Optional.of(zentrale()));
        when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> {
            Room saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        mockMvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"locationId": 1, "name": "Elbe", "floor": "EG", "capacity": 8, "equipment": "BEAMER", "powerKw": 1.5}
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", URL + "/1"))
            .andExpect(content().json(ELBE_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void createRoom_unknownLocation_returns404() throws Exception {
        mockMvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"locationId": 999, "name": "Elbe", "floor": "EG", "capacity": 8, "powerKw": 1.5}
                    """))
            .andExpect(status().isNotFound());

        verify(roomRepository, never()).save(any());
    }

    @Test
    void createRoom_withoutCapacity_returns400() throws Exception {
        when(locationRepository.findById(1L)).thenReturn(Optional.of(zentrale()));
        when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"locationId": 1, "name": "Elbe", "floor": "EG", "equipment": "BEAMER", "powerKw": 1.5}
                    """))
            .andExpect(status().isBadRequest());

        verify(roomRepository, never()).save(any());
    }

    @Test
    void patchRoom_changesOnlyGivenAttributes() throws Exception {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(elbe()));
        when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(patch(URL + "/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"capacity": 10}
                    """))
            .andExpect(status().isOk())
            .andExpect(content().json(
                ELBE_JSON.replace("\"capacity\": 8", "\"capacity\": 10"), JsonCompareMode.STRICT));
    }

    @Test
    void patchRoom_unknownId_returns404() throws Exception {
        mockMvc.perform(patch(URL + "/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isNotFound());
    }

    @Test
    void deleteRoom_returns204() throws Exception {
        Room room = elbe();
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));

        mockMvc.perform(delete(URL + "/1"))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

        verify(roomRepository).delete(room);
    }

    @Test
    void deleteRoom_unknownId_returns404() throws Exception {
        mockMvc.perform(delete(URL + "/999"))
            .andExpect(status().isNotFound());

        verify(roomRepository, never()).delete(any(Room.class));
    }

    @Test
    void deleteRoom_withBookings_returns409() throws Exception {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(elbe()));
        when(bookingRepository.existsByRoomId(1L)).thenReturn(true);

        mockMvc.perform(delete(URL + "/1"))
            .andExpect(status().isConflict());

        verify(roomRepository, never()).delete(any(Room.class));
    }

    @Test
    void bookRoom_returns201WithBookingRoomAndLocation() throws Exception {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(elbe()));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking saved = invocation.getArgument(0);
            saved.setId(7L);
            return saved;
        });

        mockMvc.perform(post(URL + "/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BOOKING_REQUEST))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/v1/bookings/7"))
            .andExpect(content().json("""
                {
                  "id": 7,
                  "booker": "anna",
                  "count": 5,
                  "startTime": "2099-06-01T07:00:00Z",
                  "endTime": "2099-06-01T08:00:00Z",
                  "status": "CONFIRMED",
                  "room": %s
                }
                """.formatted(ELBE_JSON), JsonCompareMode.STRICT));
    }

    @Test
    void bookRoom_tooManyAttendees_returns400() throws Exception {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(elbe()));

        mockMvc.perform(post(URL + "/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BOOKING_REQUEST.replace("\"count\": 5", "\"count\": 9")))
            .andExpect(status().isBadRequest());

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void bookRoom_unknownRoom_returns404() throws Exception {
        mockMvc.perform(post(URL + "/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BOOKING_REQUEST))
            .andExpect(status().isNotFound());
    }

    @Test
    void bookRoom_overlap_returns409() throws Exception {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(elbe()));
        when(bookingRepository.existsByRoomIdAndStatusAndStartTimeBeforeAndEndTimeAfter(
                eq(1L), eq(BookingStatus.CONFIRMED),
                at("2099-06-01T08:00:00Z"),
                at("2099-06-01T07:00:00Z")))
            .thenReturn(true);

        mockMvc.perform(post(URL + "/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BOOKING_REQUEST))
            .andExpect(status().isConflict());

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createRoom_withoutLocationId_returns400() throws Exception {
        mockMvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name": "Elbe", "floor": "EG", "capacity": 8, "powerKw": 1.5}
                    """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void patchRoom_invalidValues_returns400() throws Exception {
        for (String body : List.of("{\"capacity\": -5}", "{\"name\": \" \"}", "{\"powerKw\": 0}")) {
            mockMvc.perform(patch(URL + "/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
                .andExpect(status().isBadRequest());
        }

        verify(roomRepository, never()).save(any());
    }

    @Test
    void bookRoom_invalidFields_returns400() throws Exception {
        for (String body : List.of(
                BOOKING_REQUEST.replace("anna", " "),
                BOOKING_REQUEST.replace("\"count\": 5", "\"count\": 0"),
                BOOKING_REQUEST.replace("2099", "2020"),
                "{}")) {
            mockMvc.perform(post(URL + "/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
                .andExpect(status().isBadRequest());
        }

        verify(bookingRepository, never()).save(any());
    }

    private static ZonedDateTime at(String instant) {
        return argThat(time -> time != null && time.toInstant().equals(Instant.parse(instant)));
    }

    private static Location zentrale() {
        return Location.builder().id(1L).name("Zentrale")
            .openingHours(new OpeningHours(DayOfWeek.MONDAY, DayOfWeek.FRIDAY, LocalTime.of(7, 0), LocalTime.of(19, 0)))
            .build();
    }

    private static Room elbe() {
        return Room.builder()
            .id(1L)
            .name("Elbe")
            .floor("EG")
            .capacity(8)
            .equipment(Equipment.BEAMER)
            .powerKw(1.5)
            .location(zentrale())
            .build();
    }
}
