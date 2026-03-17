package com.singgih.activemq.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Konfigurasi Swagger / OpenAPI 3 untuk dokumentasi REST API.
 *
 * Dokumentasi dapat diakses melalui:
 * - Swagger UI : http://localhost:8080/swagger-ui.html
 * - JSON spec  : http://localhost:8080/v3/api-docs
 */
@Configuration
public class SwaggerConfig {

    /**
     * Mendefinisikan metadata utama dokumentasi API:
     * - Judul, deskripsi, versi
     * - Informasi kontak pengembang
     * - Lisensi
     * - Daftar tag/grup endpoint
     */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Spring Boot ActiveMQ API")
                        .description(
                                "REST API untuk mengirim pesan ke Apache ActiveMQ. " +
                                "Mendukung dua jenis messaging:\n\n" +
                                "- **Queue** (Point-to-Point): Pesan dikirim ke satu consumer\n" +
                                "- **Topic** (Publish-Subscribe): Pesan disiarkan ke semua subscriber"
                        )
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Singgih")
                                .email("singgih@example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .tags(List.of(
                        // Tag untuk mengelompokkan endpoint di Swagger UI
                        new Tag()
                                .name("Health")
                                .description("Endpoint untuk memeriksa status dan kesehatan aplikasi"),
                        new Tag()
                                .name("Order")
                                .description("Endpoint untuk mengirim pesan order ke ActiveMQ Queue"),
                        new Tag()
                                .name("Notification")
                                .description("Endpoint untuk mengirim notifikasi via Queue (point-to-point) atau Topic (broadcast)")
                ));
    }
}
