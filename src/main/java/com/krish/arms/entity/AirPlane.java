package com.krish.arms.entity;

// AirPlane.java
// This entity represents an airplane and its route, including available seats and distance.
// It is mapped to the 'airplane' table in the database and is used for flight and seat management.

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@DynamicUpdate
@Table(name =  "airplane")
public class AirPlane {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  int id;
    private String start;
    private String end;
    private int avlSeat;
    private double numOfKm;
}
