package pt.ul.fc.css.tascaeats.kafka;

import java.time.LocalDateTime;

public record DeliveryStatusEvent(
    Long orderId,
    Long deliveryId,
    Long courierId,
    String status,
    LocalDateTime pickupTime,
    LocalDateTime deliveryTime) {}
