package de.learning.roombook.booking;

import java.time.ZonedDateTime;

import de.learning.roombook.room.Room;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Getter
@Setter 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor 
public class Booking {
    @Id 
    @GeneratedValue(strategy=GenerationType.AUTO)
    private Long id;

    private String booker;

    private Integer count;

    private ZonedDateTime startTime;
    
    private ZonedDateTime endTime;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    @ManyToOne
    @JoinColumn(name="roomId",nullable=false)
    private Room room;


}
