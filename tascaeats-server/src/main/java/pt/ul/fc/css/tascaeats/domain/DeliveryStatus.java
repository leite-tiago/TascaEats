package pt.ul.fc.css.tascaeats.domain;

/**
 * Estados do ciclo de vida de uma entrega.
 *
 * <p>"O sistema deve manter o registo das entregas, associando o entregador, o pedido e os horários
 * de retirada e entrega no cliente final."
 *
 * <p>Regra de negócio: "Um entregador não pode fazer duas entregas ao mesmo tempo." —
 * DeliveryStatus permite verificar se o courier tem uma entrega ativa.
 */
public enum DeliveryStatus {
  ASSIGNED,
  PICKED_UP,
  DELIVERED
}
