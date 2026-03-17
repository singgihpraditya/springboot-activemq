package com.singgih.activemq.producer;

import com.singgih.activemq.dto.OrderMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderProducer {

    private final JmsTemplate jmsQueueTemplate;

    @Value("${activemq.queue.order}")
    private String orderQueue;

    public void sendOrder(OrderMessage order) {
        log.info("Sending order to queue [{}]: orderId={}", orderQueue, order.getOrderId());
        jmsQueueTemplate.convertAndSend(orderQueue, order);
        log.info("Order sent successfully: {}", order.getOrderId());
    }
}
