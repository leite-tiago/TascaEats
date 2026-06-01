package pt.ul.fc.css.tascaeats.web_dto;

import java.math.BigDecimal;

public record CreateProductRequest(
    String name, String description, BigDecimal price, boolean available, String category) {}
