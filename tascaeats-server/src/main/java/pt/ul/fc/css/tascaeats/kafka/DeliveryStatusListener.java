package pt.ul.fc.css.tascaeats.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import pt.ul.fc.css.tascaeats.service.OrderService;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;
import pt.ul.fc.css.tascaeats.domain.Order;

@Component
public class DeliveryStatusListener {

    private static final Logger logger = LoggerFactory.getLogger(DeliveryStatusListener.class);
    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    public DeliveryStatusListener(ObjectMapper objectMapper, OrderService orderService) {
        this.objectMapper = objectMapper;
        this.orderService = orderService;
    }

    @KafkaListener(topics = "delivery-status-changed", groupId = "monolith-group")
    public void listen(String message) {
        try {
            DeliveryStatusEvent event = objectMapper.readValue(message, DeliveryStatusEvent.class);
            logger.info("Received DeliveryStatusEvent: {}", event);

            // Here we should update the order status
            // Depending on the status of the delivery:
            // "IN_TRANSIT" -> IN_DELIVERY
            // "DELIVERED" -> DELIVERED
            
            OrderStatus newStatus = null;
            if ("PICKED_UP".equalsIgnoreCase(event.status())) {
                newStatus = OrderStatus.IN_DELIVERY;
            } else if ("DELIVERED".equalsIgnoreCase(event.status())) {
                newStatus = OrderStatus.DELIVERED;
            }

            if (newStatus != null) {
                orderService.updateStatus(event.orderId(), newStatus);
                logger.info("Order {} status updated to {}", event.orderId(), newStatus);
            }

        } catch (Exception e) {
            logger.error("Error processing DeliveryStatusEvent", e);
        }
    }
}
