package com.singgih.activemq.controller;

import com.singgih.activemq.dto.NotificationMessage;
import com.singgih.activemq.producer.NotificationProducer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller untuk mengelola pengiriman notifikasi via ActiveMQ.
 * Mendukung dua mode pengiriman:
 * - Queue  : pesan diterima oleh satu consumer (point-to-point)
 * - Topic  : pesan diterima oleh semua subscriber (publish-subscribe / broadcast)
 */
@Tag(name = "Notification", description = "Endpoint untuk mengirim notifikasi via Queue (point-to-point) atau Topic (broadcast)")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationProducer notificationProducer;

    /**
     * Mengirim notifikasi ke Queue ActiveMQ.
     * Hanya satu consumer yang akan menerima pesan ini (point-to-point).
     */
    @Operation(
        summary = "Kirim notifikasi ke Queue (point-to-point)",
        description = "Mengirim pesan notifikasi ke ActiveMQ Queue. " +
                      "Hanya satu consumer yang akan menerima pesan. " +
                      "Field `type` mendukung nilai: EMAIL, SMS, PUSH."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Notifikasi berhasil dikirim ke queue",
        content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(value = """
                {
                  "message": "Notification sent to queue",
                  "recipient": "user@example.com",
                  "type": "EMAIL"
                }
                """)
        )
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Data notifikasi yang akan dikirim ke queue",
        content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(value = """
                {
                  "recipient": "user@example.com",
                  "subject": "Pesanan Anda Dikonfirmasi",
                  "body": "Pesanan #12345 telah dikonfirmasi dan sedang diproses.",
                  "type": "EMAIL"
                }
                """)
        )
    )
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendNotification(@RequestBody NotificationMessage request) {
        notificationProducer.sendNotification(request);

        return ResponseEntity.ok(Map.of(
                "message", "Notification sent to queue",
                "recipient", request.getRecipient(),
                "type", request.getType()
        ));
    }

    /**
     * Menyiarkan notifikasi ke semua subscriber melalui Topic ActiveMQ.
     * Semua consumer yang terdaftar pada topic akan menerima pesan yang sama.
     */
    @Operation(
        summary = "Broadcast notifikasi ke Topic (publish-subscribe)",
        description = "Menyiarkan pesan notifikasi ke ActiveMQ Topic. " +
                      "Semua subscriber yang aktif akan menerima pesan secara bersamaan."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Notifikasi berhasil di-broadcast ke semua subscriber",
        content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(value = """
                {
                  "message": "Notification broadcasted to all subscribers",
                  "subject": "Pengumuman Sistem"
                }
                """)
        )
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Data notifikasi yang akan di-broadcast ke semua subscriber",
        content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(value = """
                {
                  "recipient": "all-users",
                  "subject": "Pemeliharaan Sistem",
                  "body": "Sistem akan mengalami downtime pada pukul 02.00 - 04.00 WIB.",
                  "type": "PUSH"
                }
                """)
        )
    )
    @PostMapping("/broadcast")
    public ResponseEntity<Map<String, Object>> broadcastNotification(@RequestBody NotificationMessage request) {
        notificationProducer.broadcastNotification(request);

        return ResponseEntity.ok(Map.of(
                "message", "Notification broadcasted to all subscribers",
                "subject", request.getSubject()
        ));
    }
}
