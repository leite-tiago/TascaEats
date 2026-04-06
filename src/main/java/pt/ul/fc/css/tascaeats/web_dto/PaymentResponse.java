package pt.ul.fc.css.tascaeats.web_dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import pt.ul.fc.css.tascaeats.domain.PaymentType;

public record PaymentResponse(
    Long id,
    BigDecimal amount,
    PaymentType type,
    LocalDateTime paidAt,
    Long orderId
) {}
