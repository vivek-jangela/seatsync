package com.seatsync.backend.repository;

import com.seatsync.backend.entity.ShowSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {
    List<ShowSeat> findByShowTimeIdOrderBySeatId(Long showTimeId);
    List<ShowSeat> findByIdInAndShowTimeId(Collection<Long> ids, Long showTimeId);
}