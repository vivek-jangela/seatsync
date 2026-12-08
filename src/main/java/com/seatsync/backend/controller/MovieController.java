package com.seatsync.backend.controller;

import com.seatsync.backend.dto.MovieRequest;
import com.seatsync.backend.entity.Movie;
import com.seatsync.backend.service.MovieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {
    private final MovieService movieService;

    @GetMapping
    public List<Movie> all() { return movieService.getAll(); }

    @GetMapping("/{id}")
    public Movie one(@PathVariable Long id) { return movieService.getById(id); }

    @PostMapping
    public Movie create(@Valid @RequestBody MovieRequest r) { return movieService.create(r); }
}