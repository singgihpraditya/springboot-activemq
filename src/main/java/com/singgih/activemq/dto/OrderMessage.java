package com.singgih.activemq.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object) untuk pesan order yang dikirim ke ActiveMQ Queue.
 * Field orderId, status, dan createdAt diisi otomatis oleh server — tidak perlu dikirim dari client.
 */
@Schema(description = "Data pesan order yang dikirim ke ActiveMQ Queue")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderMessage {

    @Schema(description = "ID unik order (di-generate otomatis oleh server, tidak perlu diisi)", example = "550e8400-e29b-41d4-a716-446655440000", accessMode = Schema.AccessMode.READ_ONLY)
    private String orderId;

    @Schema(description = "Nama produk yang dipesan", example = "Laptop Gaming", requiredMode = Schema.RequiredMode.REQUIRED)
    private String productName;

    @Schema(description = "Jumlah produk yang dipesan", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private int quantity;

    @Schema(description = "Total harga pesanan dalam rupiah", example = "25000000.0", requiredMode = Schema.RequiredMode.REQUIRED)
    private double totalPrice;

    @Schema(description = "Status order (diisi otomatis: PENDING)", example = "PENDING", accessMode = Schema.AccessMode.READ_ONLY)
    private String status;

    @Schema(description = "Waktu pembuatan order (diisi otomatis oleh server)", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;
}
