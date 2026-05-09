package com.tutoring.scheduling.controller;

import com.tutoring.scheduling.service.BookingMetrics;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Health and metrics endpoints.
 * - GET /health probes the database with SELECT 1.
 * - GET /metrics returns the in-memory booking counters as JSON.
 */
@RestController
public class HealthController {

    private final JdbcTemplate jdbcTemplate;
    private final BookingMetrics bookingMetrics;

    public HealthController(JdbcTemplate jdbcTemplate, BookingMetrics bookingMetrics) {
        this.jdbcTemplate = jdbcTemplate;
        this.bookingMetrics = bookingMetrics;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> result = new LinkedHashMap<>();
        String dbStatus;
        HttpStatus httpStatus;

        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            dbStatus = "UP";
            httpStatus = HttpStatus.OK;
        } catch (Exception e) {
            dbStatus = "DOWN";
            httpStatus = HttpStatus.SERVICE_UNAVAILABLE;
        }

        result.put("status", dbStatus.equals("UP") ? "UP" : "DOWN");
        result.put("db", dbStatus);
        result.put("notification", "UNKNOWN");
        result.put("time", Instant.now().toString());
        return ResponseEntity.status(httpStatus).body(result);
    }

    @GetMapping("/metrics")
    public Map<String, Object> metrics() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("successful", bookingMetrics.getSuccessful());
        result.put("failed", bookingMetrics.getFailed());
        result.put("notificationFailures", bookingMetrics.getNotificationFailures());
        return result;
    }
}
