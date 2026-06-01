package pt.ul.fc.css.tascaeats.delivery.dto;

import java.time.LocalDateTime;

/**
 * Evento Kafka produzido pelo microserviço quando o estado de uma entrega muda.
 *
 * <p>O monólito consome este evento para atualizar o estado do pedido localmente (consistência
 * eventual).
 */
public record DeliveryStatusEvent(
    Long orderId,
    Long deliveryId,
    Long courierId,
    String status,
    LocalDateTime pickupTime,
    LocalDateTime deliveryTime) {}
