package pt.ul.fc.css.tascaeats.delivery.dto;

import java.time.LocalDateTime;
import pt.ul.fc.css.tascaeats.delivery.domain.DeliveryStatus;

public record DeliveryResponse(
    Long id,
    Long courierId,
    Long orderId,
    DeliveryStatus status,
    LocalDateTime pickupTime,
    LocalDateTime deliveryTime) {}
