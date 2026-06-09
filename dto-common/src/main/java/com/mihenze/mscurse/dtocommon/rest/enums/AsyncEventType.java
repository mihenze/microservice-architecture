package com.mihenze.mscurse.dtocommon.rest.enums;

import com.mihenze.mscurse.dtocommon.kafka.OrderCreationStatusMessage;
import com.mihenze.mscurse.dtocommon.rest.payment.CreatePaymentRequest;
import com.mihenze.mscurse.dtocommon.rest.payment.PaymentResponse;
import com.mihenze.mscurse.dtocommon.rest.payment.RefundedPaymentRequest;
import com.mihenze.mscurse.dtocommon.rest.shipment.CreateShipmentRequest;
import com.mihenze.mscurse.dtocommon.rest.shipment.ShipmentResponse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AsyncEventType {
    PAYMENT_CREATED(CreatePaymentRequest.class),
    PAYMENT_REFUNDED(RefundedPaymentRequest.class),
    SHIPMENT_CREATED(CreateShipmentRequest.class),
    ORDER_MESSAGE(OrderCreationStatusMessage.class);

    private final Class<?> payloadClass;
}
