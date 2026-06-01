package pt.ul.fc.css.tascaeats.web_dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;

public record OrderResponse(
    Long id,
    LocalDateTime createdAt,
    BigDecimal totalPrice,
    AddressDto deliveryAddress,
    OrderStatus status,
    Long customerId,
    List<OrderItemResponse> items,
    List<Long> reviewedRestaurantIds) {}
