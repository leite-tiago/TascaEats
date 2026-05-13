package pt.ul.fc.css.tascaeats.delivery.exception;

/** Exceção lançada quando um recurso solicitado não existe no microserviço de entregas. */
public class NotFoundException extends RuntimeException {

  public NotFoundException(String message) {
    super(message);
  }

  public NotFoundException(String message, Throwable cause) {
    super(message, cause);
  }
}
