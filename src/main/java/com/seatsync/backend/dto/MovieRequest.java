package com.seatsync.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class MovieRequest {
    @NotBlank
    private String title;
    private String language;
    private Integer durationMinutes;
    private String posterUrl;
}