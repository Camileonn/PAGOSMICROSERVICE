package com.university.microservices.pagos_service.service.chain;

import com.university.microservices.pagos_service.model.Pago;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

@Service
public class ValidationProcessor {

    @Autowired
    private BalanceValidationHandler balanceValidationHandler;
    
    @PostConstruct
    public void init() {
        // Inicializar la cadena si hay más handlers, por ahora solo está Balance
        // Ejemplo: customerValidationHandler.setNextHandler(balanceValidationHandler);
    }
    
    public boolean process(Pago pago) {
        return balanceValidationHandler.validate(pago);
    }
}
