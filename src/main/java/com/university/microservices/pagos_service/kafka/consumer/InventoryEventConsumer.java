package com.university.microservices.pagos_service.kafka.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class InventoryEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(InventoryEventConsumer.class);

    @KafkaListener(topics = "inventory_update_events", groupId = "pago-group")
    public void consumeInventoryEvent(String message) {
        logger.info("Received inventory_update_events message: {}", message);
        // Si el evento indica que el stock fue reservado exitosamente:
        // Procesar pago...
        // Emitir payment_received_events
    }
}
