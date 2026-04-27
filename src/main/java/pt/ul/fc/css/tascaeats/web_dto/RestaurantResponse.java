package pt.ul.fc.css.tascaeats.web_dto;

import pt.ul.fc.css.tascaeats.domain.RestaurantStatus;

public record RestaurantResponse(Long id, String name, String nif, String address, String city, RestaurantStatus status, Long adminId, Long currentMenuId) {}
