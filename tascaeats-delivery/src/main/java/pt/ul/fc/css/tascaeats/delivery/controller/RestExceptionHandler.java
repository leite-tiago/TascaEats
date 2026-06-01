package pt.ul.fc.css.tascaeats.delivery.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pt.ul.fc.css.tascaeats.delivery.exception.BusinessException;
import pt.ul.fc.css.tascaeats.delivery.exception.NotFoundException;

/**
 * Tratamento global de exceções do microserviço de entregas.
 *
 * <p>Mapeia exceções de domínio para os códigos HTTP apropriados.
 */
@RestControllerAdvice
public class RestExceptionHandler {

  @ExceptionHandler(BusinessException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiErrorResponse handleBusinessException(BusinessException ex) {
    return new ApiErrorResponse(ex.getMessage());
  }

  @ExceptionHandler(NotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ApiErrorResponse handleNotFoundException(NotFoundException ex) {
    return new ApiErrorResponse(ex.getMessage());
  }

  /** Resposta de erro padrão da API. */
  public record ApiErrorResponse(String message) {}
}
