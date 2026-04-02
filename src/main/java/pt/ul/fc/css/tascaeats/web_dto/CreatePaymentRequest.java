package pt.ul.fc.css.tascaeats.web_dto;

import java.math.BigDecimal;

import pt.ul.fc.css.tascaeats.domain.PaymentType;

public record CreatePaymentRequest(PaymentType type,BigDecimal amount) {}
