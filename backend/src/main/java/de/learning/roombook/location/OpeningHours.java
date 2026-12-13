package de.learning.roombook.location;

import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder 
@Embeddable
@Getter
@AllArgsConstructor
@NoArgsConstructor 
public class OpeningHours {

    @Enumerated(EnumType.STRING)
    @NotNull
    @Column(nullable = false)
    private DayOfWeek fromDay;

    @Enumerated(EnumType.STRING)
    @NotNull
    @Column(nullable = false)
    private DayOfWeek toDay;

    @NotNull
    @Column(nullable = false)
    private LocalTime fromTime;
    
    @NotNull
    @Column(nullable = false)
    private LocalTime toTime;
}
