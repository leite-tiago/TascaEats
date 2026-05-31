package pt.ul.fc.css.tascaeats.delivery.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import pt.ul.fc.css.tascaeats.delivery.dto.CourierEvent;

@Component
public class CourierEventListener {

    private static final Logger logger = LoggerFactory.getLogger(CourierEventListener.class);
    private final ObjectMapper objectMapper;
    private final CourierService courierService;

    public CourierEventListener(ObjectMapper objectMapper, CourierService courierService) {
        this.objectMapper = objectMapper;
        this.courierService = courierService;
    }

    @KafkaListener(topics = "courier-events", groupId = "delivery-group")
    public void listen(String message) {
        try {
            CourierEvent event = objectMapper.readValue(message, CourierEvent.class);
            logger.info("Received CourierEvent: {}", event);
            courierService.syncCourier(event);
            logger.info("Successfully synchronized courier {}", event.externalId());
        } catch (Exception e) {
            logger.error("Error processing CourierEvent", e);
        }
    }
}
