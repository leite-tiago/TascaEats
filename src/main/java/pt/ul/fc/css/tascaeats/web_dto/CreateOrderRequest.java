package pt.ul.fc.css.tascaeats.web_dto;

import java.util.List;

public record CreateOrderRequest(
    Long customerId, Long deliveryAddressId, List<OrderItemRequest> items) {}
