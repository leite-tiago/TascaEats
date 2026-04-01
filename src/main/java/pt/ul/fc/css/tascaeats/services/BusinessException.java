package pt.ul.fc.css.tascaeats.services;

/**
 * Exceção lançada quando há violação de regras de negócio.
 * 
 * Exemplos:
 * - Tentar criar pedido a restaurante fechado
 * - Tentar cancelar pedido já em preparo
 * - Tentar atribuir 2 entregas simultâneas ao mesmo entregador
 * - Entregador não está disponível
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
