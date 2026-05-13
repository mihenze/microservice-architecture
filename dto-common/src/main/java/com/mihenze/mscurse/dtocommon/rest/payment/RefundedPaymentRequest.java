package com.mihenze.mscurse.dtocommon.rest.payment;

import com.fasterxml.jackson.annotation.JsonTypeName;
import com.mihenze.mscurse.dtocommon.rest.enums.Currency;
import com.mihenze.mscurse.dtocommon.rest.enums.PaymentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonTypeName("RefundedPaymentRequest")
@Schema(description = "Запрос на возврат оплаты")
public class RefundedPaymentRequest {
    Long orderId;
    PaymentType type;
    BigDecimal amount;
    Currency currency;
}
