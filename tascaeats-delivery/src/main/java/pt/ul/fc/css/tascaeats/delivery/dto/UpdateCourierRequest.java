package pt.ul.fc.css.tascaeats.delivery.dto;

public record UpdateCourierRequest(
    String name, String email, String address, String city, boolean available, boolean active) {}
