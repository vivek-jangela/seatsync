package com.seatsync.backend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter
public class ShowTimeRequest {
    @NotNull private Long movieId;
    @NotNull private LocalDateTime startTime;
    @NotNull private String screen;
    @NotNull private BigDecimal price;
}