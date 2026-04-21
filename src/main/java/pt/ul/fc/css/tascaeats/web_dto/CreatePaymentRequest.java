package pt.ul.fc.css.tascaeats.web_dto;

import java.math.BigDecimal;

public record CreatePaymentRequest(
    String paymentType, 
    BigDecimal amount,
    String cardFlag,
    String phoneNumber,
    BigDecimal changeAmount
) {}
