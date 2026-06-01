package pt.ul.fc.css.tascaeats.delivery.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import pt.ul.fc.css.tascaeats.delivery.dto.ManualAssignmentEvent;
import pt.ul.fc.css.tascaeats.delivery.domain.Courier;
import pt.ul.fc.css.tascaeats.delivery.repository.CourierRepository;

@Component
public class ManualAssignmentListener {

    private static final Logger logger = LoggerFactory.getLogger(ManualAssignmentListener.class);
    private final ObjectMapper objectMapper;
    private final DeliveryManagementService deliveryManagementService;
    private final CourierRepository courierRepository;

    public ManualAssignmentListener(
            ObjectMapper objectMapper, 
            DeliveryManagementService deliveryManagementService,
            CourierRepository courierRepository) {
        this.objectMapper = objectMapper;
        this.deliveryManagementService = deliveryManagementService;
        this.courierRepository = courierRepository;
    }

    @KafkaListener(topics = "manual-courier-assignment-requested", groupId = "delivery-group")
    public void listen(String message) {
        try {
            ManualAssignmentEvent event = objectMapper.readValue(message, ManualAssignmentEvent.class);
            logger.info("Received ManualAssignmentEvent: {}", event);
            
            Courier courier = courierRepository.findByExternalId(event.courierId())
                .orElseThrow(() -> new IllegalArgumentException("Courier not found with external ID: " + event.courierId()));
            
            try {
                deliveryManagementService.assignCourier(event.orderId(), courier.getId(), event.deliveryAddress());
                logger.info("Successfully manually assigned courier {} to order {}", courier.getId(), event.orderId());
            } catch (Exception e) {
                logger.error("Failed manual courier assignment for order {}", event.orderId(), e);
            }
        } catch (Exception e) {
            logger.error("Error processing ManualAssignmentEvent", e);
        }
    }
}
