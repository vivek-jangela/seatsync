package com.seatsync.backend.controller;

import com.seatsync.backend.dto.LockRequest;
import com.seatsync.backend.dto.LockResponse;
import com.seatsync.backend.dto.SeatResponse;
import com.seatsync.backend.service.SeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/shows/{showId}/seats")
@RequiredArgsConstructor
public class SeatController {
    private final SeatService seatService;

    @GetMapping
    public List<SeatResponse> seatMap(@PathVariable Long showId) {
        return seatService.getSeatMap(showId);
    }

    @PostMapping("/lock")
    public LockResponse lock(@PathVariable Long showId,
                             @Valid @RequestBody LockRequest r,
                             Authentication auth) {
        return seatService.lockSeats(showId, r.getShowSeatIds(), auth.getName());
    }
}