package pt.ul.fc.css.tascaeats.web_dto;

import java.util.List;

public record MenuRequest(String name, List<Long> productIds) {}
