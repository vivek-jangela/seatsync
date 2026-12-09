package com.seatsync.backend.dto;

import com.seatsync.backend.entity.SeatStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class SeatResponse {
    private Long showSeatId;
    private String seatNumber;
    private SeatStatus status;
}