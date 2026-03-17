package com.singgih.activemq.consumer;

import com.singgih.activemq.dto.NotificationMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationConsumer {

    // Listener untuk Queue (point-to-point)
    @JmsListener(
        destination = "${activemq.queue.notification}",
        containerFactory = "jmsListenerContainerFactory"
    )
    public void receiveNotification(NotificationMessage notification) {
        log.info("=== NOTIFICATION RECEIVED (Queue) ===");
        log.info("Recipient : {}", notification.getRecipient());
        log.info("Subject   : {}", notification.getSubject());
        log.info("Type      : {}", notification.getType());
        log.info("Body      : {}", notification.getBody());
        log.info("=====================================");

        sendNotification(notification);
    }

    // Subscriber 1 untuk Topic (broadcast)
    @JmsListener(
        destination = "${activemq.topic.broadcast}",
        containerFactory = "topicListenerContainerFactory"
    )
    public void receiveBroadcast(NotificationMessage notification) {
        log.info("=== BROADCAST RECEIVED (Topic) - Subscriber 1 ===");
        log.info("Subject : {}", notification.getSubject());
        log.info("Body    : {}", notification.getBody());
        log.info("=================================================");
    }

    private void sendNotification(NotificationMessage notification) {
        switch (notification.getType()) {
            case "EMAIL" -> log.info("Sending EMAIL to {}: {}", notification.getRecipient(), notification.getSubject());
            case "SMS"   -> log.info("Sending SMS to {}: {}", notification.getRecipient(), notification.getBody());
            case "PUSH"  -> log.info("Sending PUSH notification to {}", notification.getRecipient());
            default      -> log.warn("Unknown notification type: {}", notification.getType());
        }
    }
}
