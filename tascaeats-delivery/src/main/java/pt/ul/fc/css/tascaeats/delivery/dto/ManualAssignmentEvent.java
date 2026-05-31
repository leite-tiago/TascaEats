package pt.ul.fc.css.tascaeats.delivery.dto;

public record ManualAssignmentEvent(
    Long orderId,
    Long courierId,
    String deliveryAddress
) {}
