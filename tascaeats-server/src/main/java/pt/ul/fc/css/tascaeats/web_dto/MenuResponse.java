package pt.ul.fc.css.tascaeats.web_dto;

import java.util.List;

public record MenuResponse(Long id, String name, List<ProductResponse> products, List<Long> restaurantIds) {}
