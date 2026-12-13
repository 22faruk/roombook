package de.learning.roombook.booking;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import de.learning.roombook.location.Location;
import de.learning.roombook.room.Equipment;
import de.learning.roombook.room.Room;
import de.learning.roombook.room.RoomRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookingController.class)
@Import(BookingService.class)
class BookingControllerTest {

    private static final String URL = "/api/v1/bookings";

    private static final String BOOKING_JSON = """
        {
          "id": 7,
          "booker": "anna",
          "count": 5,
          "startTime": "2099-06-01T07:00:00Z",
          "endTime": "2099-06-01T08:00:00Z",
          "status": "CONFIRMED",
          "room": {
            "id": 1,
            "name": "Elbe",
            "floor": "EG",
            "capacity": 8,
            "equipment": "BEAMER",
            "powerKw": 1.5,
            "location": {"id": 1, "name": "Zentrale"}
          }
        }
        """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingRepository bookingRepository;

    @MockitoBean
    private RoomRepository roomRepository;

    @Test
    void getBookings_returnsIdAndTimes() throws Exception {
        when(bookingRepository.findAll()).thenReturn(List.of(booking("2099-06-01T07:00:00Z")));

        mockMvc.perform(get(URL))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                [{"id": 7, "startTime": "2099-06-01T07:00:00Z", "endTime": "2099-06-01T08:00:00Z"}]
                """, JsonCompareMode.STRICT));
    }

    @Test
    void getBookings_withoutData_returnsEmptyList() throws Exception {
        mockMvc.perform(get(URL))
            .andExpect(status().isOk())
            .andExpect(content().json("[]", JsonCompareMode.STRICT));
    }

    @Test
    void getBooking_returnsAllDetails() throws Exception {
        when(bookingRepository.findById(7L)).thenReturn(Optional.of(booking("2099-06-01T07:00:00Z")));

        mockMvc.perform(get(URL + "/7"))
            .andExpect(status().isOk())
            .andExpect(content().json(BOOKING_JSON, JsonCompareMode.STRICT));
    }

    @Test
    void getBooking_unknownId_returns404() throws Exception {
        mockMvc.perform(get(URL + "/999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void cancelBooking_returnsCanceledBooking() throws Exception {
        when(bookingRepository.findById(7L)).thenReturn(Optional.of(booking("2099-06-01T07:00:00Z")));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(patch(URL + "/7"))
            .andExpect(status().isOk())
            .andExpect(content().json(
                BOOKING_JSON.replace("CONFIRMED", "CANCELED"), JsonCompareMode.STRICT));
    }

    @Test
    void cancelBooking_unknownId_returns404() throws Exception {
        mockMvc.perform(patch(URL + "/999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void cancelBooking_alreadyCanceled_returns409() throws Exception {
        Booking canceled = booking("2099-06-01T07:00:00Z");
        canceled.setStatus(BookingStatus.CANCELED);
        when(bookingRepository.findById(7L)).thenReturn(Optional.of(canceled));

        mockMvc.perform(patch(URL + "/7"))
            .andExpect(status().isConflict());

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void cancelBooking_alreadyStarted_returns409() throws Exception {
        when(bookingRepository.findById(7L)).thenReturn(Optional.of(booking("2020-06-01T07:00:00Z")));

        mockMvc.perform(patch(URL + "/7"))
            .andExpect(status().isConflict());

        verify(bookingRepository, never()).save(any());
    }

    private static Booking booking(String start) {
        Room room = Room.builder()
            .id(1L)
            .name("Elbe")
            .floor("EG")
            .capacity(8)
            .equipment(Equipment.BEAMER)
            .powerKw(1.5)
            .location(Location.builder().id(1L).name("Zentrale").build())
            .build();

        return Booking.builder()
            .id(7L)
            .booker("anna")
            .count(5)
            .startTime(ZonedDateTime.parse(start))
            .endTime(ZonedDateTime.parse(start).plusHours(1))
            .status(BookingStatus.CONFIRMED)
            .room(room)
            .build();
    }
}
