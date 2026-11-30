package de.learning.roombook.location;

import java.time.DayOfWeek;
import java.time.LocalTime;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder 
@Embeddable
@Getter
@AllArgsConstructor
public class OpeningHours {

    @Enumerated(EnumType.STRING)
    private DayOfWeek fromDay;

    @Enumerated(EnumType.STRING)
    private DayOfWeek toDay;

    private LocalTime fromTime;
    
    private LocalTime toTime;
}
