package pt.ul.fc.css.tascaeats.web_dto;

import java.math.BigDecimal;

public record ProductResponse(
    Long id,
    String name,
    String description,
    BigDecimal price,
    boolean available,
    Long restaurantId,
    String restaurantName
) {}
