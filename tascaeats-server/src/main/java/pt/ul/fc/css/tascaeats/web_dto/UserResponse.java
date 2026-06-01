package pt.ul.fc.css.tascaeats.web_dto;

import pt.ul.fc.css.tascaeats.domain.UserRole;

public record UserResponse(
    Long id,
    String name,
    String email,
    String address,
    String city,
    UserRole role,
    boolean active,
    boolean courierAvailable) {}
