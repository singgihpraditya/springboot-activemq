package com.singgih.activemq.controller;

import com.singgih.activemq.dto.OrderMessage;
import com.singgih.activemq.producer.OrderProducer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Controller untuk mengelola pengiriman pesan order ke ActiveMQ Queue.
 * Mendukung pengiriman satu order maupun pengiriman massal (bulk).
 */
@Tag(name = "Order", description = "Endpoint untuk mengirim pesan order ke ActiveMQ Queue")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderProducer orderProducer;

    /**
     * Mengirim satu order ke queue ActiveMQ.
     * Order ID akan di-generate otomatis dengan UUID, status default "PENDING".
     */
    @Operation(
        summary = "Kirim satu order",
        description = "Membuat dan mengirim satu pesan order ke ActiveMQ Queue. " +
                      "Field `orderId`, `status`, dan `createdAt` akan diisi otomatis oleh server."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Order berhasil dikirim ke queue",
        content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(value = """
                {
                  "message": "Order sent to queue",
                  "orderId": "550e8400-e29b-41d4-a716-446655440000",
                  "status": "PENDING"
                }
                """)
        )
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Data order yang akan dikirim (orderId, status, createdAt tidak perlu diisi)",
        content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(value = """
                {
                  "productName": "Laptop Gaming",
                  "quantity": 2,
                  "totalPrice": 25000000
                }
                """)
        )
    )
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendOrder(@RequestBody OrderMessage request) {
        String orderId = UUID.randomUUID().toString();

        OrderMessage order = OrderMessage.builder()
                .orderId(orderId)
                .productName(request.getProductName())
                .quantity(request.getQuantity())
                .totalPrice(request.getTotalPrice())
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        orderProducer.sendOrder(order);

        return ResponseEntity.ok(Map.of(
                "message", "Order sent to queue",
                "orderId", orderId,
                "status", "PENDING"
        ));
    }

    /**
     * Mengirim beberapa order sekaligus (bulk) ke queue ActiveMQ.
     * Data order di-generate otomatis dengan nama produk "Product-1", "Product-2", dst.
     */
    @Operation(
        summary = "Kirim order secara massal (bulk)",
        description = "Mengirim sejumlah order dummy ke ActiveMQ Queue sekaligus. " +
                      "Berguna untuk pengujian beban (load testing) queue."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Semua order berhasil dikirim ke queue",
        content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(value = """
                {
                  "message": "5 orders sent to queue"
                }
                """)
        )
    )
    @PostMapping("/send-bulk")
    public ResponseEntity<Map<String, Object>> sendBulkOrders(
            @Parameter(description = "Jumlah order yang akan dikirim (default: 5)", example = "5")
            @RequestParam(defaultValue = "5") int count) {

        for (int i = 1; i <= count; i++) {
            OrderMessage order = OrderMessage.builder()
                    .orderId(UUID.randomUUID().toString())
                    .productName("Product-" + i)
                    .quantity(i)
                    .totalPrice(i * 10000.0)
                    .status("PENDING")
                    .createdAt(LocalDateTime.now())
                    .build();
            orderProducer.sendOrder(order);
        }

        return ResponseEntity.ok(Map.of(
                "message", count + " orders sent to queue"
        ));
    }
}
