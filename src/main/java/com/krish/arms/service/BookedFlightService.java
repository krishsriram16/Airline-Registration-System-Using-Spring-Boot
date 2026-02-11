package com.krish.arms.service;

import com.krish.arms.entity.BookedFlight;
import com.krish.arms.repo.BookedFlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class BookedFlightService {
    private static final Logger logger = LoggerFactory.getLogger(BookedFlightService.class);

    @Autowired
    private BookedFlightRepository bookedFlightRepository;

    public BookedFlight saveBooking(BookedFlight booking) {
        logger.info("Attempting to save booking: {}", booking);
        BookedFlight savedBooking = bookedFlightRepository.save(booking);
        logger.info("Successfully saved booking with ID: {}", savedBooking.getId());
        return savedBooking;
    }

    public List<BookedFlight> getAllBookings() {
        List<BookedFlight> bookings = bookedFlightRepository.findAll();
        logger.info("Retrieved {} bookings from database", bookings.size());
        return bookings;
    }
} 