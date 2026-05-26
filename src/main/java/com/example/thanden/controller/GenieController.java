package com.example.thanden.controller;

import com.example.thanden.dto.*;
import com.example.thanden.service.GenieService;
import com.example.thanden.service.HistoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/than-den")
public class GenieController {

    private final GenieService genieService;
    private final HistoryService historyService;

    public GenieController(GenieService genieService, HistoryService historyService) {
        this.genieService = genieService;
        this.historyService = historyService;
    }

    @PostMapping("/wishes/items")
    public ResponseEntity<WishResponse> createMagicItem(
            @Valid @RequestBody CreateItemRequest request
    ) {
        WishResponse response = genieService.createMagicItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/wishes/items/{id}/status")
    public ResponseEntity<WishResponse> updateItemStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateItemStatusRequest request
    ) {
        WishResponse response = genieService.updateItemStatus(id, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/wishes/career-advice")
    public ResponseEntity<WishResponse> giveCareerAdvice(
            @Valid @RequestBody CareerAdviceRequest request
    ) {
        WishResponse response = genieService.giveCareerAdvice(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<?> getHistory() {
        return ResponseEntity.ok(historyService.getAllHistory());
    }

    @GetMapping("/status")
    public ResponseEntity<GenieStatus> getStatus() {
        return ResponseEntity.ok(genieService.getStatus());
    }
}