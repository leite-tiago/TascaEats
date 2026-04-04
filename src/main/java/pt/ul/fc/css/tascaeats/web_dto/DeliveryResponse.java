package pt.ul.fc.css.tascaeats.web_dto;

import java.time.LocalDateTime;

import pt.ul.fc.css.tascaeats.domain.DeliveryStatus;

public record DeliveryResponse(
    Long id,
    Long courierId,
    Long orderId,
    DeliveryStatus status,
    LocalDateTime pickupTime,
    LocalDateTime deliveryTime
) {}
