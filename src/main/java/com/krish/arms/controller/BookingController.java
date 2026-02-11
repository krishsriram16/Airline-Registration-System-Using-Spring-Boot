package com.krish.arms.controller;

import com.krish.arms.dto.BookingDto;
import com.krish.arms.entity.Booking;
import com.krish.arms.entity.User;
import com.krish.arms.repo.UserRepository;
import com.krish.arms.service.BookingService;
import com.krish.arms.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// BookingController.java
// This REST controller handles all API endpoints related to flight bookings, including creating bookings, fetching user bookings, and sending boarding pass emails.
// It connects the frontend booking flow to the backend booking logic and database.
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @PostMapping("/check-price")
    public ResponseEntity<Double> checkPrice(@RequestBody BookingDto bookingDto) {
        return bookingService.checkPrice(bookingDto);
    }

    @PostMapping("/create")
    public ResponseEntity<String> createBooking(@RequestBody BookingDto bookingDto) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body("User not authenticated");
        }

        String userEmail = auth.getName();
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        bookingDto.setEmail(userEmail);
        ResponseEntity<String> response = bookingService.createBooking(bookingDto);
        
        if (response.getStatusCode().is2xxSuccessful()) {
            // Extract booking ID from response and return it for redirection
            String bookingId = response.getBody();
            return ResponseEntity.ok(bookingId);
        }
        
        return response;
    }

    @GetMapping("/user")
    public ResponseEntity<List<Booking>> getUserBookings() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        String userEmail = auth.getName();
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Booking> bookings = bookingService.getBookingsByUser(user);
        // Ensure passenger information is included in the response
        bookings.forEach(booking -> {
            // Add any additional passenger info processing here if needed
        });
        
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(@PathVariable int id) {
        return ResponseEntity.ok(bookingService.getBookingById(id));
    }

    @PostMapping("/send-email")
    public ResponseEntity<String> sendBoardingPassEmail(@RequestBody Map<String, Object> request) {
        try {
            String email = (String) request.get("email");
            // If a single passenger object is provided, send only that boarding pass
            if (request.containsKey("passenger")) {
                var passenger = (Map<String, Object>) request.get("passenger");
                Booking temp = new Booking();
                temp.setFlightNumber((String) passenger.getOrDefault("flightNumber", ""));
                temp.setFromLocation((String) passenger.getOrDefault("fromLocation", ""));
                temp.setToLocation((String) passenger.getOrDefault("toLocation", ""));
                temp.setTravelDate(passenger.get("travelDate") != null ? java.time.LocalDate.parse(passenger.get("travelDate").toString()) : null);
                temp.setPassengerName((String) passenger.getOrDefault("passengerName", ""));
                temp.setPassengerEmail(email);
                temp.setPassengerMobile((String) passenger.getOrDefault("passengerMobile", ""));
                temp.setSeatNumber((String) passenger.getOrDefault("seatNumber", ""));
                // Price may be string or number
                Object priceObj = passenger.get("price");
                double price = 0;
                if (priceObj instanceof Number) price = ((Number) priceObj).doubleValue();
                else if (priceObj != null) price = Double.parseDouble(priceObj.toString());
                temp.setPrice(price);
                emailService.sendBoardingPass(temp);
                return ResponseEntity.ok("Email sent successfully");
            }

            // NEW: If passengers array is present, use it to build allBookings
            if (request.containsKey("passengers") && request.containsKey("flightDetails")) {
                var objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                var passengers = (java.util.List<Object>) request.get("passengers");
                var flightDetails = (Map<String, Object>) request.get("flightDetails");
                java.util.List<Booking> allBookings = new java.util.ArrayList<>();
                for (Object obj : passengers) {
                    var passenger = (java.util.Map) obj;
                    Booking temp = new Booking();
                    temp.setFlightNumber((String) flightDetails.getOrDefault("flightNumber", ""));
                    temp.setFromLocation((String) flightDetails.getOrDefault("from", ""));
                    temp.setToLocation((String) flightDetails.getOrDefault("to", ""));
                    temp.setTravelDate(flightDetails.get("date") != null ? java.time.LocalDate.parse(flightDetails.get("date").toString()) : null);
                    temp.setPassengerName((String) passenger.getOrDefault("name", ""));
                    temp.setPassengerEmail(email);
                    temp.setPassengerMobile((String) passenger.getOrDefault("mobile", ""));
                    temp.setSeatNumber((String) passenger.getOrDefault("seat", ""));
                    temp.setPrice(flightDetails.get("price") != null ? Double.parseDouble(flightDetails.get("price").toString()) : 0);
                    allBookings.add(temp);
                }
                emailService.sendAllBoardingPasses(email, allBookings);
                return ResponseEntity.ok("Email(s) sent successfully");
            }

            Integer bookingId = request.get("bookingId") != null ? Integer.parseInt(request.get("bookingId").toString()) : null;
            Booking booking = null;
            if (bookingId != null) {
                booking = bookingService.getBookingById(bookingId);
            } else {
                // fallback: get latest booking for user
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.isAuthenticated()) {
                    String userEmail = auth.getName();
                    User user = userRepository.findByEmail(userEmail).orElse(null);
                    if (user != null) {
                        var bookings = bookingService.getBookingsByUser(user);
                        if (!bookings.isEmpty()) {
                            booking = bookings.get(bookings.size() - 1);
                        }
                    }
                }
            }
            if (booking == null) return ResponseEntity.badRequest().body("No booking found");

            // If passengersJson is present, send email for each passenger
            if (booking.getPassengersJson() != null) {
                var objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                var passengers = objectMapper.readValue(booking.getPassengersJson(), java.util.List.class);
                java.util.List<Booking> allBookings = new java.util.ArrayList<>();
                for (Object obj : passengers) {
                    var passenger = (java.util.Map) obj;
                    Booking temp = new Booking();
                    temp.setFlightNumber(booking.getFlightNumber());
                    temp.setFromLocation(booking.getFromLocation());
                    temp.setToLocation(booking.getToLocation());
                    temp.setTravelDate(passenger.get("travelDate") != null ? java.time.LocalDate.parse(passenger.get("travelDate").toString()) : null);
                    temp.setPassengerName((String) passenger.getOrDefault("name", ""));
                    temp.setPassengerEmail(email);
                    temp.setPassengerMobile((String) passenger.getOrDefault("mobile", ""));
                    temp.setSeatNumber((String) passenger.getOrDefault("seat", ""));
                    temp.setPrice(booking.getPrice());
                    allBookings.add(temp);
                }
                emailService.sendAllBoardingPasses(email, allBookings);
                return ResponseEntity.ok("Email(s) sent successfully");
            }

            // fallback: old logic
            Booking temp = new Booking();
            temp.setFlightNumber(booking.getFlightNumber());
            temp.setFromLocation(booking.getFromLocation());
            temp.setToLocation(booking.getToLocation());
            temp.setTravelDate(booking.getTravelDate());
            temp.setPassengerName(booking.getPassengerName());
            temp.setPassengerEmail(email);
            temp.setPassengerMobile(booking.getPassengerMobile());
            temp.setSeatNumber(booking.getSeatNumber());
            temp.setPrice(booking.getPrice());
            emailService.sendBoardingPass(temp);
            return ResponseEntity.ok("Email sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send email: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBooking(@PathVariable int id) {
        try {
            bookingService.deleteBooking(id);
            return ResponseEntity.ok("Booking deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to delete booking: " + e.getMessage());
        }
    }
} 