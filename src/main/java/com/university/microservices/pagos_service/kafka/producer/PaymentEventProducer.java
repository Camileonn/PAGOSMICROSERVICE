package com.university.microservices.pagos_service.kafka.producer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventProducer {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void sendPaymentReceived(String event) {
        kafkaTemplate.send("payment_received_events", event);
    }
}
