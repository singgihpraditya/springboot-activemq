package com.singgih.activemq.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO (Data Transfer Object) untuk pesan notifikasi yang dikirim ke ActiveMQ.
 * Dapat dikirim ke Queue (point-to-point) maupun Topic (broadcast).
 */
@Schema(description = "Data pesan notifikasi yang dikirim ke ActiveMQ Queue atau Topic")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage {

    @Schema(description = "Alamat atau identitas penerima notifikasi", example = "user@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String recipient;

    @Schema(description = "Judul atau subjek notifikasi", example = "Pesanan Anda Dikonfirmasi", requiredMode = Schema.RequiredMode.REQUIRED)
    private String subject;

    @Schema(description = "Isi pesan notifikasi", example = "Pesanan #12345 telah dikonfirmasi dan sedang diproses.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String body;

    @Schema(description = "Jenis saluran notifikasi. Nilai yang didukung: EMAIL, SMS, PUSH", example = "EMAIL", allowableValues = {"EMAIL", "SMS", "PUSH"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String type; // EMAIL, SMS, PUSH
}
