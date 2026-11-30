package de.learning.roombook.room;

import de.learning.roombook.location.Location;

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
@AllArgsConstructor 
@NoArgsConstructor 
public class Room {
    @Id 
    @GeneratedValue(strategy=GenerationType.AUTO)
    private Long id;

    private String name;

    private String floor;

    private Integer capacity;

    @Enumerated(EnumType.STRING)
    private Equipment equipment;

    private Double powerKwDouble;

    @ManyToOne
    @JoinColumn(name="locationId",nullable=true)
    private Location location;
}
