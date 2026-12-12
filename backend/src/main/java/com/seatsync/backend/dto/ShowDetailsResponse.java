package com.seatsync.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ShowDetailsResponse {
    private Long showId;
    private String movieTitle;
    private String screen;
    private LocalDateTime startTime;
    private BigDecimal price;
}