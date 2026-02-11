package com.krish.arms.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.krish.arms.entity.Booking;
import com.krish.arms.entity.User;
import com.krish.arms.repo.UserRepository;
import com.krish.arms.service.BookingService;
import lombok.RequiredArgsConstructor;
import com.fasterxml.jackson.databind.ObjectMapper;

// PublicController.java
// This controller handles public and user-facing web routes, including the main index, booking, payment, and boarding pass pages.
// It manages the main user flow and page rendering for the airline booking system.

@Controller
@RequiredArgsConstructor
public class PublicController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    @GetMapping("/")
    public String index() {
        return "User/index";
    }

    @GetMapping("/contact")
    public String contact() {
        return "User/contact";
    }

    @GetMapping("/user-booking")
    public String booking(Model model) {
        return "User/booking";
    }

    @GetMapping("/flight-options")
    public String flightOptions(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam String date,
            @RequestParam int passengers,
            Model model
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/api/v1/auth/login";
        }

        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("date", date);
        model.addAttribute("passengers", passengers);
        model.addAttribute("flights", generateSampleFlights());
        return "User/flight-options";
    }

    private List<Map<String, Object>> generateSampleFlights() {
        List<Map<String, Object>> flights = new ArrayList<>();

        // Sample flight 1
        Map<String, Object> flight1 = new HashMap<>();
        flight1.put("flightNumber", "KA123");
        flight1.put("departureTime", "10:00 AM");
        flight1.put("arrivalTime", "12:00 PM");
        flight1.put("price", 5000);
        flights.add(flight1);

        // Sample flight 2
        Map<String, Object> flight2 = new HashMap<>();
        flight2.put("flightNumber", "KA124");
        flight2.put("departureTime", "2:00 PM");
        flight2.put("arrivalTime", "4:00 PM");
        flight2.put("price", 6000);
        flights.add(flight2);

        // Sample flight 3
        Map<String, Object> flight3 = new HashMap<>();
        flight3.put("flightNumber", "KA125");
        flight3.put("departureTime", "6:00 PM");
        flight3.put("arrivalTime", "8:00 PM");
        flight3.put("price", 4500);
        flights.add(flight3);

        return flights;
    }

    @GetMapping("/payment")
    public String payment(
            @RequestParam String flightNumber,
            @RequestParam int price,
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam String date,
            @RequestParam int passengers,
            Model model
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/api/v1/auth/login";
        }

        model.addAttribute("flightNumber", flightNumber);
        model.addAttribute("price", price);
        model.addAttribute("amount", price * passengers);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("date", date);
        model.addAttribute("passengers", passengers);
        model.addAttribute("passengerCount", passengers);
        return "User/payment";
    }

    @GetMapping("/boarding-pass")
    public String boardingPass(
            @RequestParam(required = false) String bookingId,
            @RequestParam(required = false) String group,
            Model model
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/api/v1/auth/login";
        }
        String userEmail = auth.getName();
        User user = userRepository.findByEmail(userEmail).orElse(null);
        if (group != null && user != null) {
            List<Booking> groupBookings = bookingService.getBookingsByUser(user).stream()
                .filter(b -> group.equals(b.getGroupId()))
                .toList();
            model.addAttribute("user", user);
            if (!groupBookings.isEmpty()) {
                model.addAttribute("allBookings", groupBookings);
                model.addAttribute("booking", groupBookings.get(0));
                return "User/boarding-pass";
            } else {
                // fallback: show latest booking as single boarding pass
                var bookings = bookingService.getBookingsByUser(user);
                Booking booking = null;
                if (!bookings.isEmpty()) {
                    booking = bookings.get(bookings.size() - 1);
                }
                model.addAttribute("booking", booking);
                return "User/boarding-pass";
            }
        }
        Booking booking = null;
        if (bookingId != null) {
            try {
                booking = bookingService.getBookingById(Integer.parseInt(bookingId));
            } catch (Exception e) { /* ignore */ }
        }
        if (booking == null && user != null) {
            // fallback: get latest booking for user
            var bookings = bookingService.getBookingsByUser(user);
            if (!bookings.isEmpty()) {
                booking = bookings.get(bookings.size() - 1);
            }
        }
        model.addAttribute("user", user);
        model.addAttribute("booking", booking);
        // Show all bookings for the same flight/date as the latest booking
        if (booking != null) {
            final Booking bookingFinal = booking;
            List<Booking> allForFlight = bookingService.getBookingsByUser(user).stream()
                .filter(b -> b.getFlightNumber().equals(bookingFinal.getFlightNumber())
                    && b.getTravelDate().equals(bookingFinal.getTravelDate())
                    && b.getFromLocation().equals(bookingFinal.getFromLocation())
                    && b.getToLocation().equals(bookingFinal.getToLocation()))
                .toList();
            model.addAttribute("allBookings", allForFlight);
        }
        return "User/boarding-pass";
    }

    @GetMapping("/index-user")
    public String indexUser(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/api/v1/auth/login";
        }
        return "User/index-user";
    }

    // FLOW:
    // 1. index.html: login/signup
    // 2. After login: redirect to /user/my-flights (my-flights.html)
    // 3. 'Book a Flight Now' on my-flights.html -> /index-user (index-user.html)
    // 4. index-user.html form submits to /flight-options (flight-options.html)
    // 5. On flight-options.html, user selects airline -> /payment (payment.html)
    // 6. On payment.html, after payment -> /boarding-pass (boarding-pass.html)
    // 7. weight-calculator.html always accessible at /weight-calculator
}