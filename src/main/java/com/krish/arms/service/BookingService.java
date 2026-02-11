package com.krish.arms.service;

import com.krish.arms.dto.BookingDto;
import com.krish.arms.entity.AirPlane;
import com.krish.arms.entity.Booking;
import com.krish.arms.entity.User;
import com.krish.arms.repo.BookingRepo;
import com.krish.arms.repo.PlaneRepo;
import com.krish.arms.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import jakarta.mail.MessagingException;
import com.fasterxml.jackson.databind.ObjectMapper;

// BookingService.java
// This service contains the business logic for creating, retrieving, and managing flight bookings.
// It handles seat availability, price calculation, user association, and booking persistence.
@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepo bookingRepo;
    private final UserRepository userRepository;
    private final PlaneRepo planeRepo;
    private final EmailService emailService;
    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    public List<Booking> getAllBookings() {
        return bookingRepo.findAll();
    }

    public List<Booking> getConfirmedBookings() {
        return bookingRepo.findByIsConfirmedTrue();
    }

    public List<Booking> getPendingBookings() {
        return bookingRepo.findByIsConfirmedFalse();
    }

    public ResponseEntity<Double> checkPrice(BookingDto bookingDto) {
        try {
            AirPlane findPlane = planeIsAvailable(bookingDto);
            if (findPlane != null) {
                double price = calculatePrice(findPlane.getNumOfKm(), bookingDto.getNumOfSeats());
                bookingDto.setPrice(price);
                return ResponseEntity.ok(price);
            }
            return ResponseEntity.status(401).body(0.0);
        } catch (Exception e) {
            logger.error("Error checking price: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(0.0);
        }
    }

    @Transactional
    public ResponseEntity<String> createBooking(BookingDto bookingDto) {
        try {
            logger.info("Starting booking creation process for flight: {} with {} passengers", 
                bookingDto.getFlightNumber(), bookingDto.getNumOfSeats());
            
            // Get current user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null) {
                logger.error("User not authenticated");
                return ResponseEntity.status(401).body("User not authenticated");
            }

            String userEmail = authentication.getName();
            logger.info("Authenticated user email: {}", userEmail);
            
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            logger.info("Found user in database with ID: {}", user.getId());
            
            AirPlane findPlane = planeIsAvailable(bookingDto);
            if (findPlane == null) {
                logger.error("Flight not found: {} to {}", bookingDto.getStart(), bookingDto.getEnd());
                return ResponseEntity.status(401).body("Flight not found");
            }
            logger.info("Found plane: {}", findPlane);

            // Check if seats are available
            if (findPlane.getAvlSeat() - bookingDto.getNumOfSeats() < 0) {
                logger.error("Not enough seats available. Requested: {}, Available: {}", 
                    bookingDto.getNumOfSeats(), findPlane.getAvlSeat());
                return ResponseEntity.status(401).body("Seats are not available");
            }
            logger.info("Seats available. Proceeding with booking");

            // If passengersJson is present, create a booking for each passenger
            if (bookingDto.getPassengers() != null) {
                try {
                    var arr = new com.fasterxml.jackson.databind.ObjectMapper().readValue(bookingDto.getPassengers(), java.util.List.class);
                    String firstBookingId = null;
                    String groupId = java.util.UUID.randomUUID().toString();
                    System.out.println("[DEBUG] Creating group bookings with groupId: " + groupId);
                    List<String> createdSeats = new java.util.ArrayList<>();
                    for (Object obj : arr) {
                        var passenger = (java.util.Map) obj;
                        System.out.println("[DEBUG] Passenger received: " + passenger);
                        String seat = (String) passenger.getOrDefault("seat", "");
                        boolean exists = bookingRepo.findByUser(user).stream().anyMatch(b ->
                            b.getFlightNumber().equals(bookingDto.getFlightNumber()) &&
                            b.getTravelDate().equals(bookingDto.getDate()) &&
                            b.getFromLocation().equals(bookingDto.getStart()) &&
                            b.getToLocation().equals(bookingDto.getEnd()) &&
                            b.getSeatNumber().equals(seat)
                        );
                        if (exists || createdSeats.contains(seat)) continue;
                        Booking booking = new Booking();
                        double price = bookingDto.getPrice() > 0 ? bookingDto.getPrice() : calculatePrice(findPlane.getNumOfKm(), bookingDto.getNumOfSeats());
                        booking.setPrice(price);
                        booking.setFromLocation(bookingDto.getStart());
                        booking.setToLocation(bookingDto.getEnd());
                        booking.setFlightNumber(bookingDto.getFlightNumber());
                        booking.setPassengerName((String) passenger.getOrDefault("name", ""));
                        booking.setPassengerMobile((String) passenger.getOrDefault("mobile", ""));
                        booking.setPassengerEmail(bookingDto.getEmail());
                        booking.setSeatNumber(seat);
                        booking.setTravelDate(bookingDto.getDate());
                        booking.setConfirmed(true);
                        booking.setUser(user);
                        booking.setBookingDate(LocalDate.now());
                        booking.setNumOfSeats(1);
                        booking.setPassengersJson(null);
                        booking.setGroupId(groupId);
                        System.out.println("[DEBUG] Saving booking for passenger: " + booking.getPassengerName() + ", groupId: " + groupId);
                        Booking savedBooking = bookingRepo.save(booking);
                        createdSeats.add(seat);
                        if (firstBookingId == null) firstBookingId = String.valueOf(savedBooking.getId());
                    }
                    int newAvailableSeats = findPlane.getAvlSeat() - createdSeats.size();
                    findPlane.setAvlSeat(newAvailableSeats);
                    planeRepo.save(findPlane);
                    // Return groupId to frontend
                    return ResponseEntity.ok("group:" + groupId);
                } catch (Exception e) {
                    logger.error("Error creating multi-passenger bookings: {}", e.getMessage(), e);
                    return ResponseEntity.status(500).body("Error creating multi-passenger bookings: " + e.getMessage());
                }
            }
            
            // Create booking
            Booking booking = new Booking();
            double price = bookingDto.getPrice() > 0 ? bookingDto.getPrice() : calculatePrice(findPlane.getNumOfKm(), bookingDto.getNumOfSeats());
            logger.info("Calculated total price for {} passengers: ₹{}", bookingDto.getNumOfSeats(), price);
            
            booking.setPrice(price);
            booking.setFromLocation(bookingDto.getStart());
            booking.setToLocation(bookingDto.getEnd());
            booking.setFlightNumber(bookingDto.getFlightNumber());
            booking.setPassengerName(bookingDto.getPassengerName() + 
                (bookingDto.getNumOfSeats() > 1 ? " + " + (bookingDto.getNumOfSeats() - 1) + " others" : ""));
            booking.setPassengerMobile(bookingDto.getPassengerMobile());
            booking.setPassengerEmail(bookingDto.getEmail());
            booking.setSeatNumber(bookingDto.getSeatNumber() + 
                (bookingDto.getNumOfSeats() > 1 ? " +" + (bookingDto.getNumOfSeats() - 1) : ""));
            booking.setTravelDate(bookingDto.getDate());
            booking.setConfirmed(true);
            booking.setUser(user);  // Set the user association
            booking.setBookingDate(LocalDate.now());
            booking.setNumOfSeats(bookingDto.getNumOfSeats());
            
            // Save all passengers as JSON
            if (bookingDto.getPassengers() != null) {
                booking.setPassengersJson(bookingDto.getPassengers());
                try {
                    var arr = new ObjectMapper().readValue(bookingDto.getPassengers(), java.util.List.class);
                    if (!arr.isEmpty()) {
                        var first = (java.util.Map) arr.get(0);
                        booking.setPassengerName((String) first.getOrDefault("name", ""));
                        booking.setPassengerMobile((String) first.getOrDefault("mobile", ""));
                        booking.setSeatNumber((String) first.getOrDefault("seat", ""));
                    }
                } catch (Exception e) { /* ignore */ }
            }
            
            logger.info("Created booking object with user ID: {} and confirmation status: {}", 
                booking.getUser().getId(), booking.isConfirmed());
            
            // Save booking
            Booking savedBooking = bookingRepo.save(booking);
            logger.info("Saved booking to database with ID: {}, User ID: {}, and confirmation status: {}", 
                savedBooking.getId(), savedBooking.getUser().getId(), savedBooking.isConfirmed());
            
            if (savedBooking == null || savedBooking.getId() == 0) {
                logger.error("Failed to save booking - returned null or ID 0");
                throw new RuntimeException("Failed to save booking");
            }
            
            // Verify user association after save
            if (savedBooking.getUser() == null || savedBooking.getUser().getId() == 0) {
                logger.error("User association lost after save for booking ID: {}", savedBooking.getId());
                throw new RuntimeException("User association lost after save");
            }
            
            // Send confirmation email
            try {
                emailService.sendBoardingPass(savedBooking);
                logger.info("Confirmation email sent successfully for booking ID: {}", savedBooking.getId());
            } catch (MessagingException e) {
                logger.error("Failed to send confirmation email for booking ID {}: {}", 
                    savedBooking.getId(), e.getMessage());
                // Don't fail the booking just because email failed
            }
            
            // For single booking, set groupId too
            booking.setGroupId(java.util.UUID.randomUUID().toString());
            
            return ResponseEntity.ok(String.valueOf(savedBooking.getId()));
        } catch (Exception e) {
            logger.error("Error creating booking: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Error creating booking: " + e.getMessage());
        }
    }

    private AirPlane planeIsAvailable(BookingDto bookingDto) {
        return planeRepo.findByStartAndEnd(bookingDto.getStart(), bookingDto.getEnd());
    }

    private double calculatePrice(double numOfKm, int numOfSeats) {
        // Base price per km (in rupees)
        double pricePerKm = 8.0;
        // Base price per seat
        double basePricePerSeat = 2000.0;
        
        // Calculate total price: (base price per seat + distance based price) * number of seats
        double totalPrice = (basePricePerSeat + (numOfKm * pricePerKm)) * numOfSeats;
        
        // Add multi-passenger discount if applicable
        if (numOfSeats > 1) {
            double discount = 0.1; // 10% discount for multiple passengers
            totalPrice = totalPrice * (1 - discount);
        }
        
        // Ensure minimum price of ₹2000 per seat
        return Math.max(totalPrice, numOfSeats * 2000.0);
    }

    public List<Booking> getBookingsByUser(User user) {
        return bookingRepo.findByUser(user);
    }

    public Booking getBookingById(int id) {
        return bookingRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

    @Transactional
    public void deleteBooking(int id) {
        try {
            Booking booking = bookingRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Booking not found"));
            
            // Update available seats
            AirPlane plane = planeRepo.findByStartAndEnd(booking.getFromLocation(), booking.getToLocation());
            if (plane != null) {
                plane.setAvlSeat(plane.getAvlSeat() + 1); // Assuming one seat per booking
                planeRepo.save(plane);
            }
            
            bookingRepo.delete(booking);
            logger.info("Booking deleted successfully with ID: {}", id);
        } catch (Exception e) {
            logger.error("Error deleting booking: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Transactional
    public void cancelBooking(int id) {
        try {
            Booking booking = bookingRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Booking not found"));
            
            // Update available seats
            AirPlane plane = planeRepo.findByStartAndEnd(booking.getFromLocation(), booking.getToLocation());
            if (plane != null) {
                // Calculate number of seats to return (based on seat number format)
                int seatsToReturn = 1;
                if (booking.getSeatNumber().contains("+")) {
                    String[] parts = booking.getSeatNumber().split("\\+");
                    seatsToReturn = parts.length;
                }
                plane.setAvlSeat(plane.getAvlSeat() + seatsToReturn);
                planeRepo.save(plane);
            }
            
            // Set booking as cancelled
            booking.setConfirmed(false);
            bookingRepo.save(booking);
            logger.info("Booking cancelled successfully with ID: {}", id);
        } catch (Exception e) {
            logger.error("Error cancelling booking: {}", e.getMessage(), e);
            throw e;
        }
    }
}
