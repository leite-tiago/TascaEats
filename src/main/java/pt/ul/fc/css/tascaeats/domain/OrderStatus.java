package pt.ul.fc.css.tascaeats.domain;

/**
 * Estados do ciclo de vida de um pedido.
 *
 * "A cada pedido associa-se [...] o estado atual (e.g., Criado, Pago, ...)."
 *
 * Regras de negócio associadas:
 * - Um pedido não pode ser cancelado se já estiver em preparo (PREPARING ou posterior).
 * - Um pedido não avança para a cozinha sem estar pago.
 */
public enum OrderStatus {
    CREATED,
    PAID,
    PREPARING,
    READY,
    IN_DELIVERY,
    DELIVERED,
    CANCELLED
}
