package com.singgih.activemq.consumer;

import com.singgih.activemq.dto.OrderMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Service;

/**
 * OrderConsumer adalah kelas consumer JMS yang bertugas mendengarkan (listen)
 * dan memproses pesan pesanan (order) yang masuk dari queue ActiveMQ.
 *
 * Kelas ini bekerja secara asinkron — setiap kali ada pesan baru di queue,
 * Spring JMS akan secara otomatis memanggil method listener yang sesuai.
 */
@Slf4j     // Menyediakan logger otomatis via Lombok (field `log`)
@Service   // Mendaftarkan kelas ini sebagai Spring Bean (komponen service)
public class OrderConsumer {

    /**
     * Method ini akan dipanggil secara otomatis oleh Spring JMS
     * setiap kali ada pesan baru yang masuk ke queue order.
     *
     * @param order Objek OrderMessage hasil deserialisasi pesan dari queue
     *
     * Anotasi @JmsListener:
     * - destination : nama queue yang diambil dari konfigurasi application.properties
     * - containerFactory : nama bean factory yang digunakan untuk membuat listener container
     */
    @JmsListener(
        destination = "${activemq.queue.order}",           // Nama queue order (dari konfigurasi)
        containerFactory = "jmsListenerContainerFactory"   // Factory untuk listener container
    )
    public void receiveOrder(OrderMessage order) {
        // Tampilkan detail pesan order yang diterima ke log
        log.info("=== ORDER RECEIVED ===");
        log.info("Order ID     : {}", order.getOrderId());
        log.info("Product      : {}", order.getProductName());
        log.info("Quantity     : {}", order.getQuantity());
        log.info("Total Price  : {}", order.getTotalPrice());
        log.info("Status       : {}", order.getStatus());
        log.info("Created At   : {}", order.getCreatedAt());
        log.info("======================");

        // Lanjutkan ke proses bisnis: update status, simpan ke DB, kirim notifikasi, dll.
        processOrder(order);
    }

    /**
     * Method internal untuk memproses logika bisnis terkait order.
     * Dapat dikembangkan lebih lanjut sesuai kebutuhan, misalnya:
     * - Menyimpan order ke database
     * - Mengubah status order
     * - Mengirim notifikasi ke layanan lain
     *
     * @param order Objek OrderMessage yang akan diproses
     */
    private void processOrder(OrderMessage order) {
        log.info("Processing order [{}]...", order.getOrderId());

        // Tambahkan logika bisnis di sini
        // Contoh: orderRepository.save(order), notificationService.send(order), dsb.

        log.info("Order [{}] processed successfully.", order.getOrderId());
    }
}
