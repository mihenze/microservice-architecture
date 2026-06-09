package com.mihenze.mscurse.orderservice.config;

import com.mihenze.mscurse.dtocommon.kafka.OrderCreationStatus;
import com.mihenze.mscurse.dtocommon.kafka.OrderCreationStatusMessage;
import com.mihenze.mscurse.orderservice.entity.OrderStatus;
import com.mihenze.mscurse.orderservice.saga.OrderCreationSagaOrchestrator;
import com.mihenze.mscurse.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;

import java.util.function.Consumer;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class KafkaFuncConsumer {

    private final OrderService orderService;
    private final IdempotentMessageProcessor idempotentMessageProcessor;
    private final BindingProperties bindingProperties;
    private final OrderCreationSagaOrchestrator orderCreationSagaOrchestrator;

    @Bean
    public Consumer<Message<OrderCreationStatusMessage>> orderCreationStatus() {
        return message -> {

            if (message.getPayload().getOrderCreationStatus() != OrderCreationStatus.PAYMENT_REFUNDED &&
                    message.getPayload().getOrderCreationStatus() != OrderCreationStatus.DELIVERY_COMPLETED) {
                log.info("SAGA");
                orderCreationSagaOrchestrator.handleSagaEvents(message.getPayload());
            } else {

                idempotentMessageProcessor.process(
                        message,
                        payload -> {
                            switch (payload.getOrderCreationStatus()) {
                                case PAYMENT_REFUNDED -> orderService.updateOrderStatus(payload.getOrderId(),
                                        OrderStatus.CANCELED);
                                case DELIVERY_COMPLETED -> orderService.updateOrderStatus(payload.getOrderId(),
                                        OrderStatus.COMPLETED);
                            }
                            return null;
                        },
                        bindingProperties.getOrderCreationStatus()
                );
            }
        };
    }
}
