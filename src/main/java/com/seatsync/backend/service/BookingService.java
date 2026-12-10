package com.seatsync.backend.service;

import com.seatsync.backend.dto.BookingRequest;
import com.seatsync.backend.dto.BookingResponse;
import com.seatsync.backend.dto.SeatUpdate;
import com.seatsync.backend.entity.*;
import com.seatsync.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final ShowSeatRepository showSeatRepository;
    private final ShowTimeRepository showTimeRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher events;

    @Transactional
    public BookingResponse confirm(BookingRequest r, String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        ShowTime show = showTimeRepository.findById(r.getShowId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Show not found"));

        Set<Long> unique = new HashSet<>(r.getShowSeatIds());
        List<ShowSeat> seats = showSeatRepository.findByIdInAndShowTimeId(unique, show.getId());
        if (seats.size() != unique.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid seat selection");
        }

        LocalDateTime now = LocalDateTime.now();
        for (ShowSeat ss : seats) {
            boolean mine = ss.getStatus() == SeatStatus.LOCKED
                    && ss.getLockedBy() != null
                    && ss.getLockedBy().getId().equals(user.getId());
            boolean valid = mine && ss.getLockExpiry() != null && ss.getLockExpiry().isAfter(now);
            if (!valid) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Seat " + ss.getSeat().getSeatNumber() + " is not locked by you or the lock expired");
            }
        }

        // Dummy payment: asli app mein yahan payment gateway call hota
        for (ShowSeat ss : seats) {
            ss.setStatus(SeatStatus.BOOKED);
            ss.setLockedBy(null);
            ss.setLockExpiry(null);
        }

        Booking b = new Booking();
        b.setUser(user);
        b.setShowTime(show);
        b.setSeats(new ArrayList<>(seats));
        b.setTotalAmount(show.getPrice().multiply(BigDecimal.valueOf(seats.size())));
        bookingRepository.save(b);
        events.publishEvent(new SeatUpdate(show.getId(),
                seats.stream().map(ShowSeat::getId).toList(), SeatStatus.BOOKED));
        return toResponse(b);
    }

    @Transactional
    public BookingResponse cancel(Long bookingId, String email) {
        Booking b = bookingRepository.findById(bookingId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
        if (!b.getUser().getEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found");
        }
        if (b.getStatus() != BookingStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking is already cancelled");
        }
        if (b.getShowTime().getStartTime().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Show has already started");
        }
        for (ShowSeat ss : b.getSeats()) {
            ss.setStatus(SeatStatus.AVAILABLE);
            ss.setLockedBy(null);
            ss.setLockExpiry(null);
        }
        b.setStatus(BookingStatus.CANCELLED);
        events.publishEvent(new SeatUpdate(b.getShowTime().getId(),
                b.getSeats().stream().map(ShowSeat::getId).toList(), SeatStatus.AVAILABLE));
        return toResponse(b);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> myBookings(String email) {
        return bookingRepository.findByUserEmailOrderByBookedAtDesc(email)
                .stream().map(this::toResponse).toList();
    }

    private BookingResponse toResponse(Booking b) {
        List<String> seatNumbers = b.getSeats().stream()
                .map(ss -> ss.getSeat().getSeatNumber()).sorted().toList();
        return new BookingResponse(b.getId(), b.getShowTime().getMovie().getTitle(),
                b.getShowTime().getScreen(), b.getShowTime().getStartTime(),
                seatNumbers, b.getTotalAmount(), b.getStatus(), b.getBookedAt());
    }
}