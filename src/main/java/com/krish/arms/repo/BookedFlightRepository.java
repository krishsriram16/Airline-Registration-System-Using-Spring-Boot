package com.krish.arms.repo;

import com.krish.arms.entity.BookedFlight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// BookedFlightRepository.java
// This repository provides CRUD operations for the BookedFlight entity, allowing access to booked flight records in the database.
@Repository
public interface BookedFlightRepository extends JpaRepository<BookedFlight, Long> {
} 