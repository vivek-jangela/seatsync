package com.seatsync.backend.service;

import com.seatsync.backend.dto.ShowTimeRequest;
import com.seatsync.backend.entity.*;
import com.seatsync.backend.repository.ShowTimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowTimeService {
    private final ShowTimeRepository showTimeRepository;
    private final MovieService movieService;

    public List<ShowTime> getByMovie(Long movieId) {
        return showTimeRepository.findByMovieId(movieId);
    }

    public ShowTime create(ShowTimeRequest r) {
        ShowTime s = new ShowTime();
        s.setMovie(movieService.getById(r.getMovieId()));
        s.setStartTime(r.getStartTime());
        s.setScreen(r.getScreen());
        s.setPrice(r.getPrice());
        return showTimeRepository.save(s);
    }
}