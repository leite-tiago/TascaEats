package pt.ul.fc.css.tascaeats.delivery.dto;

/**
 * Evento Kafka recebido do monólito quando um pedido está pronto para entrega.
 *
 * <p>O microserviço consome este evento para disparar a atribuição automática de entregador.
 */
public record OrderPaidEvent(Long orderId, String deliveryAddress, String customerName) {}
