package pt.ul.fc.css.tascaeats.kafka;

public record OrderPaidEvent(Long orderId, String deliveryAddress, String customerName) {}
