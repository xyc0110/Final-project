package com.example.demo.repository;

import com.example.demo.model.Revenue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RevenueRepository extends JpaRepository<Revenue, Long> {

    Optional<Revenue> findByRestaurantIdAndDate(Long restaurantId, LocalDate date);

    List<Revenue> findByRestaurantIdOrderByDate(Long restaurantId);
}
