package com.krish.arms.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Planedto {
    private int id;
    private String start;
    private String end;
    private int avlSeat;
    private double numOfKm;
    
    // Getter and setter methods
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getStart() { return start; }
    public void setStart(String start) { this.start = start; }
    
    public String getEnd() { return end; }
    public void setEnd(String end) { this.end = end; }
    
    public int getAvlSeat() { return avlSeat; }
    public void setAvlSeat(int avlSeat) { this.avlSeat = avlSeat; }
    
    public double getNumOfKm() { return numOfKm; }
    public void setNumOfKm(double numOfKm) { this.numOfKm = numOfKm; }

}
