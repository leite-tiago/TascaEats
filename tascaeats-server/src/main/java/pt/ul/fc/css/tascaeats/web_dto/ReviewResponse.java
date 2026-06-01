package pt.ul.fc.css.tascaeats.web_dto;

import java.time.LocalDateTime;

public record ReviewResponse(
    Long id,
    int rating,
    String comment,
    LocalDateTime createdAt,
    Long customerId,
    String customerName,
    Long restaurantId,
    Long orderId) {}
