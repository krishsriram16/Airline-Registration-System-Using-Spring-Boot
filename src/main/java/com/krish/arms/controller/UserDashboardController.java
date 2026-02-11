package com.krish.arms.controller;

import com.krish.arms.entity.Booking;
import com.krish.arms.entity.User;
import com.krish.arms.service.BookingService;
import com.krish.arms.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

// UserDashboardController.java
// This controller manages the user dashboard, including displaying the user's booked flights and handling booking cancellations.
// It is responsible for the 'My Flights' user panel and related actions.

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserDashboardController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    @GetMapping("/my-flights")
    public String showUserBookings(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/api/v1/auth/login";
        }

        String userEmail = auth.getName();
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Booking> userBookings = bookingService.getBookingsByUser(user);
        model.addAttribute("bookings", userBookings);
        model.addAttribute("hasBookings", !userBookings.isEmpty());
        model.addAttribute("user", user);
        return "User/my-flights";
    }

    @GetMapping("/book-flight")
    public String bookFlight() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/api/v1/auth/login";
        }
        return "redirect:/index-user";
    }

    @PostMapping("/bookings/{bookingId}/cancel")
    @ResponseBody
    public ResponseEntity<String> cancelBooking(@PathVariable int bookingId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body("User not authenticated");
        }

        String userEmail = auth.getName();
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Booking booking = bookingService.getBookingById(bookingId);
        
        // Verify the booking belongs to the user
        if (!booking.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Not authorized to cancel this booking");
        }

        bookingService.cancelBooking(bookingId);
        return ResponseEntity.ok("Booking cancelled successfully");
    }
} 