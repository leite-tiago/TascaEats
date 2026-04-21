package pt.ul.fc.css.tascaeats.web_dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
    Long id,
    BigDecimal amount,
    String paymentType, // Substitui o Enum por String (ex: "MULTIBANCO", "MBWAY", "CASH")
    LocalDateTime paidAt,
    Long orderId,
    // Campos específicos (podem ser nulos dependendo do tipo)
    String cardFlag,
    String phoneNumber,
    BigDecimal changeAmount
) {}
