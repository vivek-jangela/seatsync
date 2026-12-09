package com.seatsync.backend.repository;

import com.seatsync.backend.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByScreenOrderById(String screen);
    boolean existsByScreen(String screen);
}