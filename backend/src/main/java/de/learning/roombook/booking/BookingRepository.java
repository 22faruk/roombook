package de.learning.roombook.booking;

import java.time.ZonedDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository 
public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsByRoomId(Long roomId);

    // overlap: existing.start < newEnd and existing.end > newStart (touching is allowed)
    boolean existsByRoomIdAndStatusAndStartTimeBeforeAndEndTimeAfter(
        Long roomId, BookingStatus status, ZonedDateTime end, ZonedDateTime start);
}
