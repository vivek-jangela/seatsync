package com.seatsync.backend.service;

import com.seatsync.backend.dto.LockResponse;
import com.seatsync.backend.dto.SeatResponse;
import com.seatsync.backend.dto.SeatUpdate;
import com.seatsync.backend.entity.SeatStatus;
import com.seatsync.backend.entity.ShowSeat;
import com.seatsync.backend.entity.User;
import com.seatsync.backend.repository.ShowSeatRepository;
import com.seatsync.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SeatService {
    private static final int LOCK_MINUTES = 5;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher events;

    public List<SeatResponse> getSeatMap(Long showId) {
        List<ShowSeat> list = showSeatRepository.findByShowTimeIdOrderBySeatId(showId);
        if (list.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No seats found for this show");
        }
        LocalDateTime now = LocalDateTime.now();
        return list.stream()
                .map(ss -> new SeatResponse(ss.getId(), ss.getSeat().getSeatNumber(), effectiveStatus(ss, now)))
                .toList();
    }
    @Transactional
    public int releaseExpiredLocks() {
        List<ShowSeat> expired = showSeatRepository
                .findByStatusAndLockExpiryBefore(SeatStatus.LOCKED, LocalDateTime.now());
        if (expired.isEmpty()) return 0;

        Map<Long, List<Long>> byShow = new HashMap<>();
        for (ShowSeat ss : expired) {
            ss.setStatus(SeatStatus.AVAILABLE);
            ss.setLockedBy(null);
            ss.setLockExpiry(null);
            byShow.computeIfAbsent(ss.getShowTime().getId(), k -> new ArrayList<>()).add(ss.getId());
        }
        showSeatRepository.saveAll(expired);
        byShow.forEach((showId, ids) ->
                events.publishEvent(new SeatUpdate(showId, ids, SeatStatus.AVAILABLE)));
        return expired.size();
    }

    @Transactional
    public LockResponse lockSeats(Long showId, List<Long> ids, String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Set<Long> unique = new HashSet<>(ids);
        List<ShowSeat> seats = showSeatRepository.findByIdInAndShowTimeId(unique, showId);
        if (seats.size() != unique.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid seat selection");
        }

        LocalDateTime now = LocalDateTime.now();
        for (ShowSeat ss : seats) {
            if (!isFreeFor(ss, user, now)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Seat " + ss.getSeat().getSeatNumber() + " is not available");
            }
        }


        LocalDateTime expiry = now.plusMinutes(LOCK_MINUTES);
        for (ShowSeat ss : seats) {
            ss.setStatus(SeatStatus.LOCKED);
            ss.setLockedBy(user);
            ss.setLockExpiry(expiry);
        }
        showSeatRepository.saveAll(seats);
        events.publishEvent(new SeatUpdate(showId, new ArrayList<>(unique), SeatStatus.LOCKED));
        return new LockResponse(new ArrayList<>(unique), expiry);
    }

    private SeatStatus effectiveStatus(ShowSeat ss, LocalDateTime now) {
        if (ss.getStatus() == SeatStatus.LOCKED
                && ss.getLockExpiry() != null && ss.getLockExpiry().isBefore(now)) {
            return SeatStatus.AVAILABLE;
        }
        return ss.getStatus();
    }

    private boolean isFreeFor(ShowSeat ss, User user, LocalDateTime now) {
        SeatStatus st = effectiveStatus(ss, now);
        if (st == SeatStatus.AVAILABLE) return true;
        return st == SeatStatus.LOCKED && ss.getLockedBy() != null
                && ss.getLockedBy().getId().equals(user.getId());
    }
}