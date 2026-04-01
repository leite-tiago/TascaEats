package pt.ul.fc.css.tascaeats.services;

/**
 * Exceção lançada quando um recurso solicitado não existe.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}