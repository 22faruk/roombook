package de.learning.roombook.room;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository 
public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByLocationId(Long locationId);

    boolean existsByLocationid(Long locationId);
} 
