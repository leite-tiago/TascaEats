package pt.ul.fc.css.tascaeats.delivery.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import pt.ul.fc.css.tascaeats.delivery.dto.OrderPaidEvent;

@Component
public class OrderPaidListener {

    private static final Logger logger = LoggerFactory.getLogger(OrderPaidListener.class);
    private final ObjectMapper objectMapper;
    private final DeliveryManagementService deliveryManagementService;

    public OrderPaidListener(ObjectMapper objectMapper, DeliveryManagementService deliveryManagementService) {
        this.objectMapper = objectMapper;
        this.deliveryManagementService = deliveryManagementService;
    }

    @KafkaListener(topics = "order-paid", groupId = "delivery-group")
    public void listen(String message) {
        try {
            OrderPaidEvent event = objectMapper.readValue(message, OrderPaidEvent.class);
            logger.info("Received OrderPaidEvent: {}", event);
            
            try {
                deliveryManagementService.autoAssignCourier(event.orderId(), event.deliveryAddress());
                logger.info("Successfully assigned courier for order {}", event.orderId());
            } catch (Exception e) {
                logger.error("Failed to assign courier for order {}", event.orderId(), e);
            }
        } catch (Exception e) {
            logger.error("Error processing OrderPaidEvent", e);
        }
    }
}
