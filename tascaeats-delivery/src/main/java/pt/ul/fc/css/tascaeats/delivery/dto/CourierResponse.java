package pt.ul.fc.css.tascaeats.delivery.dto;

public record CourierResponse(
    Long id,
    Long externalId,
    String name,
    String email,
    String address,
    String city,
    boolean available,
    boolean active) {}
