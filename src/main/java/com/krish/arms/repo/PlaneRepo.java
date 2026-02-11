package com.krish.arms.repo;

import com.krish.arms.entity.AirPlane;
import com.krish.arms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// PlaneRepo.java
// This repository provides CRUD operations for the AirPlane entity, including custom queries for route-based flight lookup.
public interface PlaneRepo extends JpaRepository<AirPlane,Integer> {

    @Query("SELECT  a FROM AirPlane a WHERE a.start = ?1 AND a.end = ?2")
    AirPlane findByStartAndEnd(String start,String end);

    Optional<AirPlane> findById(int id);
}
