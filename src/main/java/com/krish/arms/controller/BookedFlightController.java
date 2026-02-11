package com.krish.arms.controller;

import com.krish.arms.entity.BookedFlight;
import com.krish.arms.service.BookedFlightService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// BookedFlightController.java
// This REST controller provides endpoints for creating and retrieving booked flight records (BookedFlight entity).
// It is used for simple booking operations and testing.

@RestController
@RequestMapping("/api/bookings")
public class BookedFlightController {
    private static final Logger logger = LoggerFactory.getLogger(BookedFlightController.class);

    @Autowired
    private BookedFlightService bookedFlightService;

    @PostMapping
    public ResponseEntity<BookedFlight> createBooking(@RequestBody BookedFlight booking) {
        logger.info("Received booking request: {}", booking);
        BookedFlight savedBooking = bookedFlightService.saveBooking(booking);
        logger.info("Booking saved successfully with ID: {}", savedBooking.getId());
        return ResponseEntity.ok(savedBooking);
    }

    @GetMapping
    public ResponseEntity<Iterable<BookedFlight>> getAllBookings() {
        logger.info("Received request to get all bookings");
        return ResponseEntity.ok(bookedFlightService.getAllBookings());
    }
} 