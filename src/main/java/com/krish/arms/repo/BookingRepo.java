package com.krish.arms.repo;

import com.krish.arms.entity.AirPlane;
import com.krish.arms.entity.Booking;
import com.krish.arms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// BookingRepo.java
// This repository provides CRUD operations for the Booking entity, including custom queries for user and confirmation status.
@Repository
public interface BookingRepo extends JpaRepository<Booking, Integer> {

    List<Booking> findByUser(User user);
    List<Booking> findByIsConfirmedTrue();
    List<Booking> findByIsConfirmedFalse();

}
