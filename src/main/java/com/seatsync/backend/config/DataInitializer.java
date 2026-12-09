package com.seatsync.backend.config;

import com.seatsync.backend.entity.Seat;
import com.seatsync.backend.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final SeatRepository seatRepository;

    @Override
    public void run(String... args) {
        for (String screen : List.of("Screen 1", "Screen 2")) {
            if (seatRepository.existsByScreen(screen)) continue;
            List<Seat> seats = new ArrayList<>();
            for (char row = 'A'; row <= 'E'; row++) {
                for (int n = 1; n <= 10; n++) {
                    Seat s = new Seat();
                    s.setScreen(screen);
                    s.setSeatNumber("" + row + n);
                    seats.add(s);
                }
            }
            seatRepository.saveAll(seats);
        }
    }
}