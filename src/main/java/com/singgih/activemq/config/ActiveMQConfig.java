package com.singgih.activemq.config;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.core.JmsTemplate;

/**
 * Konfigurasi utama ActiveMQ dan JMS untuk aplikasi Spring Boot.
 *
 * Format pesan yang digunakan: Protocol Buffers (protobuf)
 * Serialisasi ditangani oleh ProtobufMessageConverter.
 *
 * Bean yang dikonfigurasi:
 * - connectionFactory          : koneksi ke broker ActiveMQ
 * - jmsListenerContainerFactory: factory listener untuk Queue (point-to-point)
 * - topicListenerContainerFactory: factory listener untuk Topic (pub-sub)
 * - jmsQueueTemplate           : template pengiriman pesan ke Queue
 * - jmsTopicTemplate           : template pengiriman pesan ke Topic
 */
@Configuration
@EnableJms
public class ActiveMQConfig {

    @Value("${spring.activemq.broker-url}")
    private String brokerUrl;

    @Value("${spring.activemq.user}")
    private String username;

    @Value("${spring.activemq.password}")
    private String password;

    /**
     * Inject ProtobufMessageConverter yang menangani serialisasi/deserialisasi
     * pesan JMS menggunakan format protobuf (binary), menggantikan JSON.
     */
    @Autowired
    private ProtobufMessageConverter protobufMessageConverter;

    /**
     * Factory koneksi ke broker ActiveMQ.
     * Membaca konfigurasi URL, username, dan password dari application.properties.
     * trustAllPackages tidak diperlukan lagi karena protobuf tidak menggunakan
     * Java serialization — data dikirim sebagai byte[] murni.
     */
    @Bean
    public ActiveMQConnectionFactory connectionFactory() {
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory();
        factory.setBrokerURL(brokerUrl);
        factory.setUserName(username);
        factory.setPassword(password);
        return factory;
    }

    /**
     * Factory untuk listener Queue (mode point-to-point).
     * Setiap pesan hanya diterima oleh satu consumer.
     * Concurrency "1-5": minimal 1, maksimal 5 consumer thread berjalan bersamaan.
     */
    @Bean
    public DefaultJmsListenerContainerFactory jmsListenerContainerFactory() {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory());
        factory.setMessageConverter(protobufMessageConverter);
        factory.setConcurrency("1-5");
        factory.setPubSubDomain(false); // false = Queue mode
        return factory;
    }

    /**
     * Factory untuk listener Topic (mode publish-subscribe).
     * Setiap pesan diterima oleh semua subscriber yang aktif.
     */
    @Bean
    public DefaultJmsListenerContainerFactory topicListenerContainerFactory() {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory());
        factory.setMessageConverter(protobufMessageConverter);
        factory.setPubSubDomain(true); // true = Topic mode
        return factory;
    }

    /**
     * JmsTemplate untuk mengirim pesan ke Queue (point-to-point).
     * Digunakan oleh OrderProducer dan NotificationProducer.
     */
    @Bean
    public JmsTemplate jmsQueueTemplate() {
        JmsTemplate template = new JmsTemplate(connectionFactory());
        template.setMessageConverter(protobufMessageConverter);
        template.setPubSubDomain(false); // false = Queue mode
        return template;
    }

    /**
     * JmsTemplate untuk mengirim pesan ke Topic (publish-subscribe).
     * Digunakan oleh NotificationProducer untuk broadcast.
     */
    @Bean
    public JmsTemplate jmsTopicTemplate() {
        JmsTemplate template = new JmsTemplate(connectionFactory());
        template.setMessageConverter(protobufMessageConverter);
        template.setPubSubDomain(true); // true = Topic mode
        return template;
    }
}
