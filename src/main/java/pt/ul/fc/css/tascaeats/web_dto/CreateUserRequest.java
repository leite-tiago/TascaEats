package pt.ul.fc.css.tascaeats.web_dto;

import pt.ul.fc.css.tascaeats.domain.UserRole;

/**
 * Request para criar um utilizador.
 */
public record CreateUserRequest(
    String name,
    String email,
    String address,
    String city,
    UserRole role,
    Boolean courierAvailable
) {}
