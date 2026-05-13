package com.mihenze.mscurse.orderservice.saga;

import com.mihenze.mscurse.dtocommon.kafka.OrderCreationStatus;
import com.mihenze.mscurse.dtocommon.kafka.OrderCreationStatusMessage;
import com.mihenze.mscurse.orderservice.entity.OrderStatus;
import com.mihenze.mscurse.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCreationSagaOrchestrator {
    private final OrderService orderService;

    public void handleSagaEvents(OrderCreationStatusMessage message) {
        Long orderId = message.getOrderId();
        OrderCreationStatus status = message.getOrderCreationStatus();

        log.info("Received saga event for orderId: {}, status: {}", orderId, status);

        switch (status) {
            case DRAFT -> orderService.sendPayment(message);
            case PAYMENT_WAITING -> orderService.updateOrderStatus(message.getOrderId(), OrderStatus.PAYMENT_AWAITING);
            case PAYMENT_CONFIRM -> orderService.createAndSaveOrderShipmentMessage(message.getOrderId(), message);
            case PAYMENT_ABORT -> orderService.updateOrderStatus(message.getOrderId(), OrderStatus.NOT_PAID);
            case DELIVERY_CREATED -> orderService.updateOrderStatus(message.getOrderId(),
                    OrderStatus.DELIVERY_AWAITING);
            case DELIVERY_CANCELED -> orderService.sendPaymentRefunded(message);
            case PROCESSED -> orderService.sendDelivery(message);
        }
    }
}
