package com.krish.arms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingDto {
    private int id;
    private String start;
    private String end;
    private String flightNumber;
    private String passengerName;
    private String passengerMobile;
    private String seatNumber;
    private int numOfSeats;
    private double price;
    private double numOfKm;
    private String email;
    private LocalDate date;
    private String passengers;
    
    // Getter and setter methods
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getStart() { return start; }
    public void setStart(String start) { this.start = start; }
    
    public String getEnd() { return end; }
    public void setEnd(String end) { this.end = end; }
    
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    
    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    
    public String getPassengerMobile() { return passengerMobile; }
    public void setPassengerMobile(String passengerMobile) { this.passengerMobile = passengerMobile; }
    
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    
    public int getNumOfSeats() { return numOfSeats; }
    public void setNumOfSeats(int numOfSeats) { this.numOfSeats = numOfSeats; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public double getNumOfKm() { return numOfKm; }
    public void setNumOfKm(double numOfKm) { this.numOfKm = numOfKm; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public String getPassengers() { return passengers; }
    public void setPassengers(String passengers) { this.passengers = passengers; }
}
