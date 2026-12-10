package com.seatsync.backend.dto;

import com.seatsync.backend.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter @AllArgsConstructor
public class BookingResponse {
    private Long bookingId;
    private String movieTitle;
    private String screen;
    private LocalDateTime startTime;
    private List<String> seats;
    private BigDecimal totalAmount;
    private BookingStatus status;
    private LocalDateTime bookedAt;
}