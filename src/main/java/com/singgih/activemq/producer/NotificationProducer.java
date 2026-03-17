package com.singgih.activemq.producer;

import com.singgih.activemq.dto.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationProducer {

    private final JmsTemplate jmsQueueTemplate;
    private final JmsTemplate jmsTopicTemplate;

    @Value("${activemq.queue.notification}")
    private String notificationQueue;

    @Value("${activemq.topic.broadcast}")
    private String broadcastTopic;

    // Kirim ke Queue (point-to-point)
    public void sendNotification(NotificationMessage notification) {
        log.info("Sending notification to queue [{}]: recipient={}", notificationQueue, notification.getRecipient());
        jmsQueueTemplate.convertAndSend(notificationQueue, notification);
        log.info("Notification sent to queue: {}", notification.getSubject());
    }

    // Broadcast ke Topic (publish-subscribe)
    public void broadcastNotification(NotificationMessage notification) {
        log.info("Broadcasting notification to topic [{}]: subject={}", broadcastTopic, notification.getSubject());
        jmsTopicTemplate.convertAndSend(broadcastTopic, notification);
        log.info("Notification broadcasted: {}", notification.getSubject());
    }
}
