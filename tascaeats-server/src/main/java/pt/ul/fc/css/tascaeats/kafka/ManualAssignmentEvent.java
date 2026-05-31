package pt.ul.fc.css.tascaeats.kafka;

public record ManualAssignmentEvent(
    Long orderId,
    Long courierId,
    String deliveryAddress
) {}
