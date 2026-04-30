package pt.ul.fc.css.tascaeats.web_dto;

public record CreateRestaurantRequest(
    String name, String nif, String address, String city, Long adminId) {}
