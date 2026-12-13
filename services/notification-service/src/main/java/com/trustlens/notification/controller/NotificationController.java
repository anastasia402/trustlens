package com.trustlens.notification.controller;

import com.trustlens.notification.dto.NotificationResponse;
import com.trustlens.notification.service.NotificationService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
        NotificationService notificationService
    ) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public Page<NotificationResponse> getAll(
        @RequestParam(required = false) String eventType,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return notificationService.getAll(
            eventType,
            createPageable(page, size)
        );
    }

    @GetMapping("/correlations/{correlationId}")
    public Page<NotificationResponse> getByCorrelationId(
        @PathVariable UUID correlationId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return notificationService.getByCorrelationId(
            correlationId,
            createPageable(page, size)
        );
    }

    private Pageable createPageable(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                "Invalid pagination parameters"
            );
        }

        return PageRequest.of(
            page,
            size,
            Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.asc("id")
            )
        );
    }
}
