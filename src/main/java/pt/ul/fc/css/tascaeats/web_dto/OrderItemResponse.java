package pt.ul.fc.css.tascaeats.web_dto;

import java.math.BigDecimal;

public record OrderItemResponse(
    Long productId,
    String productName,
    int quantity,
    BigDecimal unitPrice,
    BigDecimal subtotal,
    String restaurantName,
    Long restaurantId
) {}
