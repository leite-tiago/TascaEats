package pt.ul.fc.css.tascaeats.delivery.exception;

/**
 * Exceção lançada quando há violação de regras de negócio no microserviço de entregas.
 *
 * <p>Exemplos:
 *
 * <ul>
 *   <li>Tentar atribuir 2 entregas simultâneas ao mesmo entregador
 *   <li>Entregador não está disponível
 *   <li>Tentar concluir entrega sem registar recolha
 * </ul>
 */
public class BusinessException extends RuntimeException {

  public BusinessException(String message) {
    super(message);
  }

  public BusinessException(String message, Throwable cause) {
    super(message, cause);
  }
}
