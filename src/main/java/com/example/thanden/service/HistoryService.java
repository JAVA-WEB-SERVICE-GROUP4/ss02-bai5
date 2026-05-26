package com.example.thanden.service;

import com.example.thanden.dto.WishHistory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class HistoryService {

    private final List<WishHistory> history = new CopyOnWriteArrayList<>();
    private final AtomicLong historyId = new AtomicLong(1);

    public WishHistory addHistory(
            String endpoint,
            String wishType,
            String result,
            String message,
            String requestSummary
    ) {
        WishHistory item = new WishHistory(
                historyId.getAndIncrement(),
                LocalDateTime.now(),
                endpoint,
                wishType,
                result,
                message,
                requestSummary
        );

        history.add(item);
        return item;
    }

    public List<WishHistory> getAllHistory() {
        return history;
    }
}