package pt.ul.fc.css.tascaeats.web_dto;

import pt.ul.fc.css.tascaeats.domain.UserRole;

public record LoginResponse(Long userId, String name, UserRole role, String message) {}
