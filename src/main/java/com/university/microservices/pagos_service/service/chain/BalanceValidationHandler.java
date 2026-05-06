package com.university.microservices.pagos_service.service.chain;

import com.university.microservices.pagos_service.model.Pago;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class BalanceValidationHandler extends PaymentValidationHandler {

    @Override
    public boolean validate(Pago pago) {
        if (pago.getMonto() == null || pago.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        if (nextHandler != null) {
            return nextHandler.validate(pago);
        }

        return true;
    }
}
