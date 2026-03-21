package pt.ul.fc.css.tascaeats.domain;

/**
 * Tipos de pagamento suportados pelo sistema.
 *
 * "É obrigatório que cada pedido tenha um pagamento associado,
 * que pode ser de diferentes tipos (e.g., Multibanco, MBWay, Dinheiro, ...)."
 */
public enum PaymentType {
    MULTIBANCO,
    MBWAY,
    CASH
}
