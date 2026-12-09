package com.seatsync.backend.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter @Setter
public class LockRequest {
    @NotEmpty @Size(max = 6)
    private List<Long> showSeatIds;
}