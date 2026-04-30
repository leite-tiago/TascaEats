package pt.ul.fc.css.tascaeats.web_dto;

public record ReviewRequest(
    int rating, String comment, Long customerId, Long restaurantId, Long orderId) {}
