package com.seatsync.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDateTime;
import java.util.List;

@Getter @AllArgsConstructor
public class LockResponse {
    private List<Long> showSeatIds;
    private LocalDateTime lockExpiry;
}