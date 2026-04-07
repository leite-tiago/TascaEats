package pt.ul.fc.css.tascaeats.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import pt.ul.fc.css.tascaeats.service.DeliveryService;
import pt.ul.fc.css.tascaeats.web_dto.AssignCourierRequest;
import pt.ul.fc.css.tascaeats.web_dto.DeliveryResponse;
import pt.ul.fc.css.tascaeats.web_dto.UpdateDeliveryStatusRequest;
import pt.ul.fc.css.tascaeats.web_dto.UpdateDeliveryTimeRequest;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @PostMapping("/order/{orderId}/assign")
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryResponse assignCourier(@PathVariable Long orderId, @RequestBody AssignCourierRequest request) {
        return deliveryService.assignCourier(orderId, request.courierId());
    }

    @GetMapping("/order/{orderId}")
    public DeliveryResponse getByOrderId(@PathVariable Long orderId) {
        return deliveryService.getDeliveryByOrderId(orderId);
    }

    @GetMapping("/courier/{courierId}")
    public List<DeliveryResponse> getByCourierId(@PathVariable Long courierId) {
        return deliveryService.getDeliveriesByCourier(courierId);
    }

    @PatchMapping("/{deliveryId}/pickup-time")
    public DeliveryResponse updatePickupTime(@PathVariable Long deliveryId, @RequestBody UpdateDeliveryTimeRequest request) {
        return deliveryService.updatePickupTime(deliveryId, request.time());
    }

    @PatchMapping("/{deliveryId}/delivery-time")
    public DeliveryResponse updateDeliveryTime(@PathVariable Long deliveryId, @RequestBody UpdateDeliveryTimeRequest request) {
        return deliveryService.updateDeliveryTime(deliveryId, request.time());
    }

    @PatchMapping("/{deliveryId}/status")
    public DeliveryResponse updateStatus(@PathVariable Long deliveryId, @RequestBody UpdateDeliveryStatusRequest request) {
        return deliveryService.updateStatus(deliveryId, request.status());
    }
}
