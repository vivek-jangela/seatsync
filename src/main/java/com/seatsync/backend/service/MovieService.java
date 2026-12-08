package com.seatsync.backend.service;

import com.seatsync.backend.dto.MovieRequest;
import com.seatsync.backend.entity.Movie;
import com.seatsync.backend.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieService {
    private final MovieRepository movieRepository;

    public List<Movie> getAll() {
        return movieRepository.findAll();
    }

    public Movie getById(Long id) {
        return movieRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie not found"));
    }

    public Movie create(MovieRequest r) {
        Movie m = new Movie();
        m.setTitle(r.getTitle());
        m.setLanguage(r.getLanguage());
        m.setDurationMinutes(r.getDurationMinutes());
        m.setPosterUrl(r.getPosterUrl());
        return movieRepository.save(m);
    }
}