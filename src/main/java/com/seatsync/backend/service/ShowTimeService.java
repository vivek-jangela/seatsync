package com.seatsync.backend.service;

import com.seatsync.backend.dto.ShowDetailsResponse;
import com.seatsync.backend.dto.ShowTimeRequest;
import com.seatsync.backend.entity.Seat;
import com.seatsync.backend.entity.ShowSeat;
import com.seatsync.backend.entity.ShowTime;
import com.seatsync.backend.repository.SeatRepository;
import com.seatsync.backend.repository.ShowSeatRepository;
import com.seatsync.backend.repository.ShowTimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowTimeService {
    private final ShowTimeRepository showTimeRepository;
    private final MovieService movieService;
    private final SeatRepository seatRepository;
    private final ShowSeatRepository showSeatRepository;

    public List<ShowTime> getByMovie(Long movieId) {
        return showTimeRepository.findByMovieId(movieId);
    }

    @Transactional
    public ShowTime create(ShowTimeRequest r) {
        List<Seat> seats = seatRepository.findByScreenOrderById(r.getScreen());
        if (seats.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No seats configured for screen: " + r.getScreen());
        }
        ShowTime s = new ShowTime();
        s.setMovie(movieService.getById(r.getMovieId()));
        s.setStartTime(r.getStartTime());
        s.setScreen(r.getScreen());
        s.setPrice(r.getPrice());
        ShowTime saved = showTimeRepository.save(s);

        List<ShowSeat> showSeats = seats.stream().map(seat -> {
            ShowSeat ss = new ShowSeat();
            ss.setShowTime(saved);
            ss.setSeat(seat);
            return ss;
        }).toList();
        showSeatRepository.saveAll(showSeats);
        return saved;
    }
    public ShowDetailsResponse getDetails(Long id) {
        ShowTime show = showTimeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Show not found"));
        return new ShowDetailsResponse(
                show.getId(),
                show.getMovie().getTitle(),
                show.getScreen(),
                show.getStartTime(),
                show.getPrice());
    }
}