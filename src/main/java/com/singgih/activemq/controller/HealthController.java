package com.singgih.activemq.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Controller untuk health check aplikasi.
 * Digunakan untuk memastikan aplikasi berjalan dengan normal.
 */
@Tag(name = "Health", description = "Endpoint untuk memeriksa status dan kesehatan aplikasi")
@RestController
@RequestMapping("/api")
public class HealthController {

    /**
     * Mengembalikan status terkini aplikasi beserta timestamp server.
     */
    @Operation(
        summary = "Cek status aplikasi",
        description = "Mengembalikan status kesehatan aplikasi beserta nama service dan waktu server saat ini."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Aplikasi berjalan normal",
        content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(value = """
                {
                  "status": "UP",
                  "service": "springboot-activemq",
                  "timestamp": "2024-01-01T10:00:00.000"
                }
                """)
        )
    )
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "springboot-activemq",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
