package com.seatsync.backend.controller;

import com.seatsync.backend.dto.BookingRequest;
import com.seatsync.backend.dto.BookingResponse;
import com.seatsync.backend.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    public BookingResponse confirm(@Valid @RequestBody BookingRequest r, Authentication auth) {
        return bookingService.confirm(r, auth.getName());
    }

    @GetMapping("/my")
    public List<BookingResponse> my(Authentication auth) {
        return bookingService.myBookings(auth.getName());
    }

    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id, Authentication auth) {
        return bookingService.cancel(id, auth.getName());
    }
}