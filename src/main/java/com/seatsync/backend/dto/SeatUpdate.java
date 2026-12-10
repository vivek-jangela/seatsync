package com.seatsync.backend.dto;

import com.seatsync.backend.entity.SeatStatus;
import java.util.List;

public record SeatUpdate(Long showId, List<Long> showSeatIds, SeatStatus status) {}