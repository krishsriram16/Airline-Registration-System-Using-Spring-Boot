package com.krish.arms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

// Booking.java
// This entity represents a flight booking made by a user, including flight details, passenger info, seat, price, and user association.
// It is mapped to the 'booking' table in the database and is used throughout the booking and user panel flows.

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "booking")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    private String flightNumber;
    private String fromLocation;
    private String toLocation;
    private LocalDate travelDate;
    private String passengerName;
    private String passengerMobile;
    private String passengerEmail;
    private String seatNumber;
    private double price;
    @Column(name = "is_confirmed", nullable = false, columnDefinition = "bit(1) default 0")
    private boolean isConfirmed;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    private LocalDate bookingDate;
    
    private int numOfSeats;
    
    private String passengersJson;
    
    private String groupId;
    
    // Getter and setter methods
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    
    public String getFromLocation() { return fromLocation; }
    public void setFromLocation(String fromLocation) { this.fromLocation = fromLocation; }
    
    public String getToLocation() { return toLocation; }
    public void setToLocation(String toLocation) { this.toLocation = toLocation; }
    
    public LocalDate getTravelDate() { return travelDate; }
    public void setTravelDate(LocalDate travelDate) { this.travelDate = travelDate; }
    
    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    
    public String getPassengerMobile() { return passengerMobile; }
    public void setPassengerMobile(String passengerMobile) { this.passengerMobile = passengerMobile; }
    
    public String getPassengerEmail() { return passengerEmail; }
    public void setPassengerEmail(String passengerEmail) { this.passengerEmail = passengerEmail; }
    
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    
    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
    
    public boolean isConfirmed() { return isConfirmed; }
    public void setConfirmed(boolean confirmed) { isConfirmed = confirmed; }
    
    public int getNumOfSeats() { return numOfSeats; }
    public void setNumOfSeats(int numOfSeats) { this.numOfSeats = numOfSeats; }
    
    public String getPassengersJson() { return passengersJson; }
    public void setPassengersJson(String passengersJson) { this.passengersJson = passengersJson; }
    
    public String getGroupId() { return groupId; }
    public void setGroupId(String groupId) { this.groupId = groupId; }
    
    // For backward compatibility
    public void setBStart(String start) {
        this.fromLocation = start;
    }
    
    public void setBEnd(String end) {
        this.toLocation = end;
    }
    
    public void setBNumOfseat(int numOfSeats) {
        // This is handled differently in the new system
        // Each passenger gets their own booking
    }
    
    @PrePersist
    protected void onCreate() {
        if (bookingDate == null) {
            bookingDate = LocalDate.now();
        }
    }
}
