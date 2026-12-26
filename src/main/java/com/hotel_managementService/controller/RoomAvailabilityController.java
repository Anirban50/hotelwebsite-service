package com.hotel_managementService.controller;

import com.hotel_managementService.entity.RoomAvailability;
import com.hotel_managementService.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
public class RoomAvailabilityController {

    private final UserService userService;

    public RoomAvailabilityController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/check-availability")
    public ResponseEntity<Boolean> checkAvailability(
            @RequestParam String roomNo,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkin,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkout) {

        boolean available = userService.isRoomAvailable(roomNo, checkin, checkout);
        return ResponseEntity.ok(available);
    }

    @PostMapping("/book")
    public ResponseEntity<?> bookRoom(@RequestBody RoomAvailability booking) {
        if (!userService.isRoomAvailable(booking.getRoomNo(), booking.getCheckin(), booking.getCheckout())) {
            return ResponseEntity.badRequest()
                    .body("Room " + booking.getRoomNo() + " is not available for these dates.");
        }
        RoomAvailability saved = userService.bookRoom(booking);
        return ResponseEntity.ok(saved);
    }
}
