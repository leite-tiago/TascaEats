package pt.ul.fc.css.tascaeats.delivery.dto;

public record CourierEvent(
    String action, // "CREATE", "UPDATE", "DELETE"
    Long externalId,
    String name,
    String email,
    String address,
    String city,
    boolean available,
    boolean active
) {}
