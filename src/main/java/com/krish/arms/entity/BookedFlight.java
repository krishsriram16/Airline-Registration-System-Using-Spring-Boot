package com.krish.arms.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import java.time.LocalDate;

// BookedFlight.java
// This entity represents a record of a booked flight, storing basic flight and passenger details.
// It is mapped to the 'booked_flights' table in the database and is used for simple flight booking records.
@Entity
@Table(name = "booked_flights")
@Data
public class BookedFlight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fromLocation;
    private String toLocation;
    private LocalDate travelDate;
    private String passengerName;
    private String mobileNumber;
    private String flightNumber;
    private String seatNumber;
} 