package com.university.microservices.pagos_service.service.chain;

import com.university.microservices.pagos_service.model.Pago;

public abstract class PaymentValidationHandler {
    protected PaymentValidationHandler nextHandler;

    public void setNextHandler(PaymentValidationHandler nextHandler) {
        this.nextHandler = nextHandler;
    }

    public abstract boolean validate(Pago pago);
}
