package com.university.microservices.pagos_service.controller;

import com.university.microservices.pagos_service.model.Pago;
import com.university.microservices.pagos_service.repository.PagoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/pagos")
public class PagoController {

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private com.university.microservices.pagos_service.service.chain.ValidationProcessor validationProcessor;

    @Autowired
    private com.university.microservices.pagos_service.kafka.producer.PaymentEventProducer paymentEventProducer;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @PostMapping("/procesar")
    public ResponseEntity<?> procesarPago(@RequestBody Pago pago) {
        try {
            if (!validationProcessor.process(pago)) {
                return ResponseEntity.badRequest().body("Validación fallida: Monto inválido.");
            }
            pago.setStatus("PROCESADO");
            Pago saved = pagoRepository.save(pago);
            
            // Paso 1: POST / PAGOS -> Crear pago -> Kafka Topico payment_received_events
            paymentEventProducer.sendPaymentReceived(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(saved));
            
            return new ResponseEntity<>(saved, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Fallo en pago: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pago> getPagoById(@PathVariable String id) {
        return pagoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/orden/{id}")
    public ResponseEntity<Pago> getPagoByOrdenId(@PathVariable String id) {
        return pagoRepository.findByOrdenId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/reembolso")
    public ResponseEntity<?> reembolsoPago(@PathVariable String id) {
        try {
            return pagoRepository.findById(id).map(pago -> {
                pago.setStatus("REEMBOLSADO");
                return ResponseEntity.ok(pagoRepository.save(pago));
            }).orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, Object> payload = new HashMap<>();
            payload.put("id", id);
            payload.put("action", "REFUND_PAYMENT");
            payload.put("error", e.getMessage());
            payload.put("error", e.getMessage());
            try {
                kafkaTemplate.send("payments_retry_jobs", id, new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(payload));
            } catch (Exception jsonEx) {}
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Fallo en reembolso, enviado a retry: " + e.getMessage());
        }
    }
}
