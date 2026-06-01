package pt.ul.fc.css.tascaeats.delivery.domain;

/**
 * Estados do ciclo de vida de uma entrega no microserviço.
 *
 * <p>Regra de negócio: "Um entregador não pode fazer duas entregas ao mesmo tempo." —
 * DeliveryStatus permite verificar se o courier tem uma entrega ativa.
 */
public enum DeliveryStatus {
  ASSIGNED,
  PICKED_UP,
  DELIVERED
}
