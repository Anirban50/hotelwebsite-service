package com.hotel_managementService.repository;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.hotel_managementService.entity.RoomAvailability;

@Repository
public interface RoomAvailabilityRepository extends JpaRepository<RoomAvailability, Integer> {

    
    boolean existsByRoomNoAndCheckinLessThanAndCheckoutGreaterThan(
            String roomNo, LocalDate requestedCheckout, LocalDate requestedCheckin);
}
