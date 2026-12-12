package com.seatsync.backend.controller;

import com.seatsync.backend.dto.ShowDetailsResponse;
import com.seatsync.backend.dto.ShowTimeRequest;
import com.seatsync.backend.entity.ShowTime;
import com.seatsync.backend.service.ShowTimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ShowTimeController {
    private final ShowTimeService showTimeService;

    @GetMapping("/movies/{movieId}/shows")
    public List<ShowTime> byMovie(@PathVariable Long movieId) {
        return showTimeService.getByMovie(movieId);
    }

    @PostMapping("/shows")
    public ShowTime create(@Valid @RequestBody ShowTimeRequest r) {
        return showTimeService.create(r);
    }
    @GetMapping("/shows/{id}")
    public ShowDetailsResponse details(@PathVariable Long id) {
        return showTimeService.getDetails(id);
    }
}