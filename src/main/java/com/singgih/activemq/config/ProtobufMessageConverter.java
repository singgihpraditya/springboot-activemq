package com.singgih.activemq.config;

import com.google.protobuf.InvalidProtocolBufferException;
import com.singgih.activemq.dto.NotificationMessage;
import com.singgih.activemq.dto.OrderMessage;
import com.singgih.activemq.proto.NotificationProto;
import com.singgih.activemq.proto.OrderProto;
import jakarta.jms.BytesMessage;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.Session;
import org.springframework.jms.support.converter.MessageConversionException;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Custom JMS MessageConverter yang menggunakan Protocol Buffers (protobuf)
 * sebagai format serialisasi pesan, menggantikan JSON (Jackson).
 *
 * Alur serialisasi (kirim):
 *   DTO → protobuf message → byte[] → JMS BytesMessage
 *
 * Alur deserialisasi (terima):
 *   JMS BytesMessage → byte[] → protobuf message → DTO
 *
 * Identifikasi tipe pesan menggunakan JMS property header "_proto_type"
 * yang disisipkan saat pengiriman dan dibaca saat penerimaan.
 */
@Component
public class ProtobufMessageConverter implements MessageConverter {

    /**
     * Nama JMS property yang digunakan untuk menyimpan tipe pesan protobuf.
     * Dibaca saat deserialisasi untuk menentukan class proto yang digunakan.
     */
    private static final String TYPE_HEADER = "_proto_type";

    // -------------------------------------------------------------------------
    // SERIALISASI: DTO → JMS BytesMessage
    // -------------------------------------------------------------------------

    /**
     * Mengubah objek DTO menjadi JMS BytesMessage berformat protobuf.
     *
     * @param object  Objek DTO yang akan dikirim (OrderMessage atau NotificationMessage)
     * @param session JMS Session untuk membuat message
     * @return JMS BytesMessage berisi data protobuf dalam format binary
     * @throws MessageConversionException jika tipe objek tidak didukung
     */
    @Override
    public Message toMessage(Object object, Session session) throws JMSException {
        byte[] protoBytes;
        String typeName;

        if (object instanceof OrderMessage dto) {
            // Konversi DTO order → proto → bytes
            protoBytes = toOrderProto(dto).toByteArray();
            typeName = "OrderMessage";

        } else if (object instanceof NotificationMessage dto) {
            // Konversi DTO notifikasi → proto → bytes
            protoBytes = toNotificationProto(dto).toByteArray();
            typeName = "NotificationMessage";

        } else {
            throw new MessageConversionException(
                "Tipe objek tidak didukung oleh ProtobufMessageConverter: " + object.getClass().getName()
            );
        }

        // Buat JMS BytesMessage dan tulis data protobuf ke dalamnya
        BytesMessage message = session.createBytesMessage();
        message.writeBytes(protoBytes);

        // Sisipkan tipe pesan sebagai JMS property header
        // Digunakan saat deserialisasi untuk mengetahui class proto yang dipakai
        message.setStringProperty(TYPE_HEADER, typeName);

        return message;
    }

    // -------------------------------------------------------------------------
    // DESERIALISASI: JMS BytesMessage → DTO
    // -------------------------------------------------------------------------

    /**
     * Mengubah JMS BytesMessage berformat protobuf kembali menjadi objek DTO.
     *
     * @param message JMS Message yang diterima dari queue/topic
     * @return Objek DTO hasil deserialisasi (OrderMessage atau NotificationMessage)
     * @throws MessageConversionException jika format pesan tidak valid
     */
    @Override
    public Object fromMessage(Message message) throws JMSException {
        if (!(message instanceof BytesMessage bytesMessage)) {
            throw new MessageConversionException(
                "ProtobufMessageConverter hanya mendukung BytesMessage, diterima: " + message.getClass().getName()
            );
        }

        // Baca tipe pesan dari JMS property header
        String typeName = message.getStringProperty(TYPE_HEADER);
        if (typeName == null) {
            throw new MessageConversionException(
                "JMS property '" + TYPE_HEADER + "' tidak ditemukan dalam pesan"
            );
        }

        // Baca semua byte dari BytesMessage
        byte[] protoBytes = new byte[(int) bytesMessage.getBodyLength()];
        bytesMessage.readBytes(protoBytes);

        try {
            // Parse bytes → proto → DTO berdasarkan tipe yang tersimpan di header
            return switch (typeName) {
                case "OrderMessage" ->
                    fromOrderProto(OrderProto.OrderMessage.parseFrom(protoBytes));

                case "NotificationMessage" ->
                    fromNotificationProto(NotificationProto.NotificationMessage.parseFrom(protoBytes));

                default -> throw new MessageConversionException(
                    "Tipe pesan tidak dikenal dalam _proto_type header: " + typeName
                );
            };

        } catch (InvalidProtocolBufferException e) {
            throw new MessageConversionException(
                "Gagal mem-parse protobuf bytes untuk tipe '" + typeName + "': " + e.getMessage(), e
            );
        }
    }

    // -------------------------------------------------------------------------
    // HELPER: Mapping DTO ↔ Protobuf (OrderMessage)
    // -------------------------------------------------------------------------

    /**
     * Mengkonversi DTO OrderMessage → protobuf OrderProto.OrderMessage.
     * createdAt dikonversi menjadi string ISO-8601.
     */
    private OrderProto.OrderMessage toOrderProto(OrderMessage dto) {
        return OrderProto.OrderMessage.newBuilder()
                .setOrderId(nullSafe(dto.getOrderId()))
                .setProductName(nullSafe(dto.getProductName()))
                .setQuantity(dto.getQuantity())
                .setTotalPrice(dto.getTotalPrice())
                .setStatus(nullSafe(dto.getStatus()))
                // LocalDateTime → String ISO-8601
                .setCreatedAt(dto.getCreatedAt() != null ? dto.getCreatedAt().toString() : "")
                .build();
    }

    /**
     * Mengkonversi protobuf OrderProto.OrderMessage → DTO OrderMessage.
     * createdAt dikonversi kembali dari string ISO-8601 ke LocalDateTime.
     */
    private OrderMessage fromOrderProto(OrderProto.OrderMessage proto) {
        return OrderMessage.builder()
                .orderId(proto.getOrderId())
                .productName(proto.getProductName())
                .quantity(proto.getQuantity())
                .totalPrice(proto.getTotalPrice())
                .status(proto.getStatus())
                // String ISO-8601 → LocalDateTime
                .createdAt(proto.getCreatedAt().isBlank() ? null : LocalDateTime.parse(proto.getCreatedAt()))
                .build();
    }

    // -------------------------------------------------------------------------
    // HELPER: Mapping DTO ↔ Protobuf (NotificationMessage)
    // -------------------------------------------------------------------------

    /**
     * Mengkonversi DTO NotificationMessage → protobuf NotificationProto.NotificationMessage.
     */
    private NotificationProto.NotificationMessage toNotificationProto(NotificationMessage dto) {
        return NotificationProto.NotificationMessage.newBuilder()
                .setRecipient(nullSafe(dto.getRecipient()))
                .setSubject(nullSafe(dto.getSubject()))
                .setBody(nullSafe(dto.getBody()))
                .setType(nullSafe(dto.getType()))
                .build();
    }

    /**
     * Mengkonversi protobuf NotificationProto.NotificationMessage → DTO NotificationMessage.
     */
    private NotificationMessage fromNotificationProto(NotificationProto.NotificationMessage proto) {
        return NotificationMessage.builder()
                .recipient(proto.getRecipient())
                .subject(proto.getSubject())
                .body(proto.getBody())
                .type(proto.getType())
                .build();
    }

    // -------------------------------------------------------------------------
    // UTILITY
    // -------------------------------------------------------------------------

    /**
     * Menghindari NullPointerException saat memasukkan nilai ke protobuf builder.
     * Protobuf tidak mengizinkan nilai null pada field string.
     */
    private String nullSafe(String value) {
        return value != null ? value : "";
    }
}
