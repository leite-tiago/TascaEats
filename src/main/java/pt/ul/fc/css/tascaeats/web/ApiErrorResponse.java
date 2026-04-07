package pt.ul.fc.css.tascaeats.web;

/**
 * Record para representar uma resposta de erro da API.
 */
public record ApiErrorResponse(int status, String message) {
}
