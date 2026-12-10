package com.seatsync.backend.config;

import com.seatsync.backend.dto.SeatUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class SeatBroadcaster {
    private final SimpMessagingTemplate messagingTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSeatUpdate(SeatUpdate update) {
        messagingTemplate.convertAndSend("/topic/shows/" + update.showId() + "/seats", update);
    }
}